package com.vioranetwork.airdropmetintasi.metin;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** GUI'den sohbete yazılarak girilen değerler için bekleme kaydı. */
public class MetinChatSession {

    public enum Type {
        YENI, CAN, BLOK, SURE, MENZIL, HASAR, KRITIK, TEXT, KOMUT
    }

    public static final class Pending {
        public final Type type;
        public final String isim;

        public Pending(Type type, String isim) {
            this.type = type;
            this.isim = isim;
        }
    }

    public static final Map<UUID, Pending> pending = new ConcurrentHashMap<UUID, Pending>();
}
