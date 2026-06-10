public class Main {
    public static void main(String[] args) {
        int[] settings = RadioGUI.showSettingsDialog(null);
        if (settings == null) {
            System.exit(0);
        }

        int K = settings[0];
        int N = settings[1];

        RadioStation station = new RadioStation(N, 15);
        station.setK(K);
        station.generateDailyPrograms(K);

        RadioGUI gui = new RadioGUI(station);
        station.setGUI(gui);

        for (int i = 0; i < station.getPrograms().size(); i++) {
            RadioProgram p = station.getPrograms().get(i);
            gui.addProgramCard(p.getName(), p.getGenre(), p.getType(), p.getDurationHours());
        }

        gui.setDay(1, N);
        gui.appendLog("Радиостанция запущена");
        gui.appendLog("Программ в сетке: " + K + ", дней: " + N);
        gui.appendLog("Нажмите «Запустить эфир»");
    }
}