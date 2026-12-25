package com.mobmoney;

import java.util.List;

/** بيانات يستقبلها اللاعب من السيرفر. لا تستعمل أي كلاس خاص بالعميل. */
public final class ClientData {
    private ClientData() {}

    public static long money;
    public static long income;
    public static List<ShopEntry> entries = List.of();
    public static boolean openRequested;

    static void receiveShop(List<ShopEntry> list) {
        entries = list;
        openRequested = true;
    }

    static void receiveBalance(long m, long i) {
        money = m;
        income = i;
    }
}
