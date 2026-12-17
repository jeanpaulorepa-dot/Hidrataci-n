package com.hidratacion;

/** Ultimo valor de sed recibido del servidor (lo usa el HUD y el bloqueo de correr). */
public final class ClientThirstData {
    public static int thirst = 20;
    public static float hydration = 5.0F;

    private ClientThirstData() {
    }

    public static void set(int t, float h) {
        thirst = t;
        hydration = h;
    }
}
