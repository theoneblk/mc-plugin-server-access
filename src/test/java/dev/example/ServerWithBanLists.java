package dev.example;

import java.lang.reflect.Proxy;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import com.destroystokyo.paper.profile.PlayerProfile;
import io.papermc.paper.ban.BanListType;
import org.bukkit.BanEntry;
import org.bukkit.BanList;
import org.bukkit.ban.IpBanList;
import org.bukkit.ban.ProfileBanList;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;

/** MockBukkit does not simulate ban lists. */
public class ServerWithBanLists extends ServerMock {

    private final Object profiles = banList(ProfileBanList.class);
    private final Object ips = banList(IpBanList.class);

    @Override
    @SuppressWarnings("rawtypes")
    public BanList getBanList(BanList.Type type) {
        return (BanList) (type == BanList.Type.IP ? ips : profiles);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <B extends BanList<E>, E> B getBanList(BanListType<B> type) {
        return (B) (type == BanListType.IP ? ips : profiles);
    }

    private static Object banList(Class<?> type) {
        Map<Object, BanEntry<?>> entries = new LinkedHashMap<>();

        return proxy(type, (method, args) -> switch (method) {
            case "addBan" -> {
                entries.put(id(args[0]), entry(args));
                yield null;
            }
            case "pardon" -> {
                entries.remove(id(args[0]));
                yield null;
            }
            case "isBanned" -> entries.containsKey(id(args[0]));
            case "getEntries", "getBanEntries" ->
                Set.copyOf(entries.values());
            default -> throw new UnsupportedOperationException(method);
        });
    }

    private static Object id(Object target) {
        return target instanceof PlayerProfile profile
                ? profile.getId() : target;
    }

    private static BanEntry<?> entry(Object[] ban) {
        Date created = new Date();

        return (BanEntry<?>) proxy(BanEntry.class,
                (method, args) -> switch (method) {
            case "getBanTarget" -> ban[0];
            case "getTarget" -> ban[0] instanceof PlayerProfile profile
                    ? profile.getName() : ban[0];
            case "getReason" -> ban[1];
            case "getExpiration" -> ban[2];
            case "getSource" -> ban[3];
            case "getCreated" -> created;
            default -> throw new UnsupportedOperationException(method);
        });
    }

    private interface Handler {
        Object call(String method, Object[] args);
    }

    private static Object proxy(Class<?> type, Handler handler) {
        return Proxy.newProxyInstance(
                type.getClassLoader(),
                new Class<?>[]{type},
                (self, method, args) -> switch (method.getName()) {
            case "hashCode" -> System.identityHashCode(self);
            case "equals" -> self == args[0];
            default -> handler.call(method.getName(), args);
        });
    }
}
