public final class TempoUtil {
    private TempoUtil() {
    }

    public static String formatarMinutoDoDia(int minuto) {
        int hora = minuto / 60;
        int minutoHora = minuto % 60;
        return String.format("%02d:%02d", hora, minutoHora);
    }
}
