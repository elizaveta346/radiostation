import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import javax.swing.Timer;

public class RadioStation {
    private MusicLibrary library;
    private ArrayList<RadioProgram> programs;
    private ArrayList<Request> requests;
    private Map<String, Integer> playedTracksCount;
    private ArrayList<RadioProgram> completedPrograms;
    private ProgramLibrary programLibrary;
    private Random random;
    private int currentDay;
    private int totalDays;
    private int currentProgramIndex;
    private int currentTrackIndex;
    private int remainingSecondsInProgram;
    private int totalRequests;
    private int fulfilledRequests;
    private int dailyRequestTarget;
    private int dailyRequestReceived;
    private int stepsUntilNextRequest;
    private String lastPlayedArtist;
    private int K;
    private Timer timer;
    private RadioGUI gui;
    private boolean running;
    private boolean finished;
    private int stepSeconds;

    public RadioStation(int totalDays, int stepMinutes) {
        this.library = new MusicLibrary();
        this.programs = new ArrayList<>();
        this.requests = new ArrayList<>();
        this.playedTracksCount = new HashMap<>();
        this.completedPrograms = new ArrayList<>();
        this.programLibrary = new ProgramLibrary();
        this.random = new Random();
        this.totalDays = totalDays;
        this.currentDay = 1;
        this.currentProgramIndex = 0;
        this.currentTrackIndex = 0;
        this.remainingSecondsInProgram = 0;
        this.totalRequests = 0;
        this.fulfilledRequests = 0;
        this.lastPlayedArtist = null;
        this.running = false;
        this.finished = false;
        this.stepSeconds = stepMinutes * 60;
    }

    //подключение gui
    public void setGUI(RadioGUI gui) {
        this.gui = gui;
    }

    //доступ к gui с проверкой
    private RadioGUI gui() {
        if (gui == null) {
            throw new IllegalStateException("GUI не подключён. Вызовите setGUI() сначала.");
        }
        return gui;
    }

    public MusicLibrary getLibrary() {
        return library;
    }

    public ArrayList<RadioProgram> getPrograms() {
        return programs;
    }

    public String getLastPlayedArtist() {
        return lastPlayedArtist;
    }

    //количество программ
    public void setK(int K) {
        this.K = K;
    }

    //завершена ли симуляция
    public boolean isFinished() {
        return finished;
    }

    //список невыполненных заявок
    public ArrayList<Request> getPendingRequests() {
        ArrayList<Request> pending = new ArrayList<>();
        for (Request request : requests) {
            if (!request.getFulfilled()) {
                pending.add(request);
            }
        }
        return pending;
    }

    //прозвучавшие треки
    public void addPlayedTrack(MusicTrack track) {
        String key = track.getTitle() + "|" + track.getArtist();
        playedTracksCount.put(key, playedTracksCount.getOrDefault(key, 0) + 1);
        lastPlayedArtist = track.getArtist();
        track.addPlay();
    }

    //создание рандомных заявок
    public void generateRandomRequest() {
        String[] types = {"трек", "исполнитель", "автор", "альбом"};
        double[] weights = {0.2, 0.35, 0.35, 0.1};
        double rand = random.nextDouble();
        String type = types[0];
        double cumulative = 0;
        //случайное определение типа заявки
        for (int i = 0; i < types.length; i++) {
            cumulative += weights[i];
            if (rand <= cumulative) {
                type = types[i];
                break;
            }
        }

        if (library.getTracks().isEmpty()) {
            return;
        }

        //случайное определение жанра
        MusicTrack randomTrack;
        if (currentProgramIndex < programs.size()) {
            String currentGenre = programs.get(currentProgramIndex).getGenre();
            ArrayList<MusicTrack> genreTracks = library.getByGenre(currentGenre);
            if (!genreTracks.isEmpty() && random.nextDouble() < 0.7) {
                randomTrack = genreTracks.get(random.nextInt(genreTracks.size()));
            } else {
                randomTrack = library.getTracks().get(random.nextInt(library.getTracks().size()));
            }
        } else {
            randomTrack = library.getTracks().get(random.nextInt(library.getTracks().size()));
        }

        String value = "";
        if (type.equals("трек")) {
            value = randomTrack.getTitle();
        } else if (type.equals("исполнитель")) {
            value = randomTrack.getArtist();
        } else if (type.equals("автор")) {
            value = randomTrack.getAuthor();
        } else if (type.equals("альбом")) {
            value = randomTrack.getAlbum();
        }

        Request newRequest = new Request(type, value);
        requests.add(newRequest);
        totalRequests = totalRequests + 1;
        dailyRequestReceived = dailyRequestReceived + 1;
        gui().appendLog("  Заявка №" + newRequest.getId() + ": " + type + " — " + value);
    }

    //выполнение заявки
    public void fulfillRequest(Request request) {
        if (!request.getFulfilled()) {
            request.setFulfilled(true);
            fulfilledRequests += 1;
            for (int i = 0; i < library.getTracks().size(); i++) {
                MusicTrack track = library.getTracks().get(i);
                if (request.matches(track)) {
                    track.addTodayRequest(currentDay);
                }
            }
        }
    }

    //ежедневное обновление программ
    public void generateDailyPrograms(int K) {
        programs = programLibrary.getRandomPrograms(K);
    }

    //сброс после окончания дня
    public void clearCurrentPrograms() {
        programs.clear();
        currentProgramIndex = 0;
        currentTrackIndex = 0;
        remainingSecondsInProgram = 0;
    }

    //генерация начала дня
    public void startDay() {
        dailyRequestTarget = 30 + random.nextInt(51);
        dailyRequestReceived = 0;
        stepsUntilNextRequest = 2 + random.nextInt(7);
        currentProgramIndex = 0;
        currentTrackIndex = 0;
        remainingSecondsInProgram = 0;
        lastPlayedArtist = null;

        clearCurrentPrograms();
        generateDailyPrograms(K);
        //обновление карточек
        gui().clearProgramCards();
        for (RadioProgram program : programs) {
            gui().addProgramCard(program.getName(), program.getGenre(), program.getType(), program.getDurationHours());
        }

        gui().setDay(currentDay, totalDays);
        gui().appendLog("Начало дня " + currentDay);
        gui().appendLog("Сгенерировано " + programs.size() + " программ");
        gui().appendLog("Ожидается " + dailyRequestTarget + " заявок");
    }

    //симуляция
    public void startSimulation() {
        if (finished){
            return;
        }
        running = true;

        if (currentDay == 1 && currentProgramIndex == 0 && remainingSecondsInProgram == 0) {
            startDay();
        }

        if (timer != null) {
            timer.stop();
        }
        timer = new Timer(250, e -> step());
        timer.start();
        gui().setStatusRunning();
    }

    public void stopSimulation() {
        running = false;
        if (timer != null) {
            timer.stop();
            timer = null;
        }
        gui().setStatusStopped();
    }

    //мгновенный проигрыш дня
    public void fastForwardDay() {
        if (finished) {
            gui().appendLog("Симуляция завершена");
            return;
        }

        boolean wasRunning = running;
        stopSimulation();
        //если последний день
        int targetDay = currentDay + 1;
        if (targetDay > totalDays) {
            while (currentDay <= totalDays) {
                if (currentProgramIndex >= programs.size()) {
                    endDay();
                    if (finished) {
                        break;
                    }
                    continue;
                }
                if (remainingSecondsInProgram <= 0) {
                    startNextProgram();
                    continue;
                }
                while (dailyRequestReceived < dailyRequestTarget) {
                    generateRandomRequest();
                }
                fastForwardCurrentProgram();
            }
            return;
        }

        while (currentDay < targetDay) {
            if (currentProgramIndex >= programs.size()) {
                endDay();
                if (finished) {
                    return;
                }
                continue;
            }
            if (remainingSecondsInProgram <= 0) {
                startNextProgram();
                continue;
            }
            while (dailyRequestReceived < dailyRequestTarget) {
                generateRandomRequest();
            }
            fastForwardCurrentProgram();
        }

        if (wasRunning && !finished) {
            startSimulation();
        }
    }

    //мгновенный проигрыш программ
    private void fastForwardCurrentProgram() {
        RadioProgram program = programs.get(currentProgramIndex);
        ArrayList<MusicTrack> playlist = program.getPlaylist();

        if (playlist.isEmpty()) {
            gui().appendLog("Программа \"" + program.getName() + "\" завершена (пустой плейлист)");
            gui().clearPlayingTrack(program.getName());
            completedPrograms.add(program);
            currentProgramIndex = currentProgramIndex + 1;
            currentTrackIndex = 0;
            remainingSecondsInProgram = 0;
            return;
        }

        for (int i = currentTrackIndex; i < playlist.size(); i++) {
            MusicTrack track = playlist.get(i);
            gui().setPlayingTrack(program.getName(), track.getTitle());
            gui().appendLog("  " + track.getTitle() + " (" + track.getArtist() + ") [" + track.getDurationFormatted() + "]");
            addPlayedTrack(track);

            ArrayList<Request> pending = getPendingRequests();
            for (Request req : pending) {
                if (req.matches(track)) {
                    fulfillRequest(req);
                }
            }
        }

        gui().appendLog("Программа \"" + program.getName() + "\" завершена");
        gui().clearPlayingTrack(program.getName());
        completedPrograms.add(program);
        currentProgramIndex = currentProgramIndex + 1;
        currentTrackIndex = 0;
        remainingSecondsInProgram = 0;
    }

    //медленная симуляция
    public void step() {
        if (!running || finished || currentDay > totalDays) return;

        //заявки
        if (dailyRequestReceived < dailyRequestTarget) {
            stepsUntilNextRequest -= 1;
            if (stepsUntilNextRequest <= 0) {
                //создание партии заявок
                int batch = 1 + random.nextInt(3);
                for (int i = 0; i < batch && dailyRequestReceived < dailyRequestTarget; i++) {
                    generateRandomRequest();
                }
                stepsUntilNextRequest = 1 + random.nextInt(5);
            }
        }

        //проигрывание треков
        int timeToPlay = stepSeconds;
        while (timeToPlay > 0) {
            //проверка окончания дня
            if (currentProgramIndex >= programs.size()) {
                endDay();
                return;
            }
            if (remainingSecondsInProgram <= 0) {
                startNextProgram();
                continue;
            }

            //текущая программа и плейлист
            RadioProgram currentProgram = programs.get(currentProgramIndex);
            ArrayList<MusicTrack> playlist = currentProgram.getPlaylist();

            //окончание программы
            if (playlist.isEmpty() || currentTrackIndex >= playlist.size()) {
                gui().appendLog("Программа \"" + currentProgram.getName() + "\" завершена");
                gui().clearPlayingTrack(currentProgram.getName());
                completedPrograms.add(currentProgram);
                currentProgramIndex += 1;
                currentTrackIndex = 0;
                remainingSecondsInProgram = 0;
                continue;
            }

            //проигрывание трека
            MusicTrack track = playlist.get(currentTrackIndex);
            int playDuration = Math.min(track.getDurationSec(), timeToPlay);
            if (playDuration >= track.getDurationSec()) {
                gui().setPlayingTrack(currentProgram.getName(), track.getTitle());
                gui().appendLog("  " + track.getTitle() + " (" + track.getArtist() + ") [" + track.getDurationFormatted() + "]");
                addPlayedTrack(track);
                currentTrackIndex += 1;

                //проверка заявки
                ArrayList<Request> pending = getPendingRequests();
                for (Request req : pending) {
                    if (req.matches(track)) {
                        fulfillRequest(req);
                    }
                }
            }

            remainingSecondsInProgram -= playDuration;
            timeToPlay -= playDuration;

            //окончание программы
            if (remainingSecondsInProgram <= 0) {
                gui().appendLog("Программа \"" + currentProgram.getName() + "\" завершена");
                gui().clearPlayingTrack(currentProgram.getName());
                completedPrograms.add(currentProgram);
                currentProgramIndex = currentProgramIndex + 1;
                currentTrackIndex = 0;
                remainingSecondsInProgram = 0;
            }
        }
    }

    //следующая программа
    private void startNextProgram() {
        if (currentProgramIndex >= programs.size()) {
            return;
        }

        RadioProgram program = programs.get(currentProgramIndex);
        program.getPlaylist().clear();
        program.compose(this);

        gui().updateProgramTracks(program.getName(), program.getPlaylist().size());

        remainingSecondsInProgram = program.getDurationHours() * 3600;
        currentTrackIndex = 0;

        gui().appendLog("");
        gui().appendLog("Начало: " + program.getName() + " (" + program.getGenre() + " | " + program.getType() + " | " + program.getDurationHours() + " ч)");
        gui().appendLog("   В плейлисте " + program.getPlaylist().size() + " треков");
        gui().setPlayingTrack(program.getName(), "");
    }

    //конец дня
    private void endDay() {
        gui().appendLog("");
        gui().appendLog("Конец дня " + currentDay);
        gui().appendLog("Поступило заявок: " + dailyRequestReceived + " из " + dailyRequestTarget);
        gui().appendLog("Выполнено заявок: " + fulfilledRequests);
        gui().appendLog("Не выполнено: " + (totalRequests - fulfilledRequests));
        if (totalRequests > 0) {
            gui().appendLog("Процент выполнения: " + (fulfilledRequests * 100 / totalRequests) + "%");
        }

        currentDay += 1;

        if (currentDay > totalDays) {
            finished = true;
            running = false;
            if (timer != null) {
                timer.stop();
            }
            gui().setStatusStopped();
            gui().appendLog("");
            gui().appendLog("Симуляция " + totalDays + " дней завершена");
            gui().appendLog("Нажмите «Остановить» для просмотра статистики");
        } else {
            startDay();
        }
    }

    //статистика
    public String getStatistics() {
        String result = "";
        result = result + "                    СТАТИСТИКА РАДИОСТАНЦИИ\n\n";
        result = result + "Фонотека\n   Всего песен: " + library.sizeMusicLibrary() + "\n\n";
        result = result + "Программы\n";
        result = result + "   Всего в сетке: " + programs.size() + "\n";
        result = result + "   Завершено: " + completedPrograms.size() + "\n";

        int daysPassed = currentDay;
        if (finished) {
            daysPassed = totalDays;
        }
        result = result + "   Дней симуляции: " + daysPassed + " из " + totalDays + "\n\n";
        result = result + "Заявки\n";
        result = result + "   Всего: " + totalRequests + "\n";
        result = result + "   Выполнено: " + fulfilledRequests + "\n";
        result = result + "   Не выполнено: " + (totalRequests - fulfilledRequests) + "\n";
        if (totalRequests > 0) {
            result = result + "   Процент выполнения: " + (fulfilledRequests * 100 / totalRequests) + "%\n";
        }
        result = result + "\n";
        result = result + "Прозвучавшие треки (всего уникальных: " + playedTracksCount.size() + ")\n";

        ArrayList<String> allKeys = new ArrayList<>();
        for (String key : playedTracksCount.keySet()) {
            allKeys.add(key);
        }
        for (int i = 0; i < allKeys.size() - 1; i++) {
            for (int j = 0; j < allKeys.size() - 1 - i; j++) {
                int value1 = playedTracksCount.get(allKeys.get(j));
                int value2 = playedTracksCount.get(allKeys.get(j + 1));
                if (value1 < value2) {
                    String temp = allKeys.get(j);
                    allKeys.set(j, allKeys.get(j + 1));
                    allKeys.set(j + 1, temp);
                }
            }
        }

        for (int i = 0; i < allKeys.size(); i++) {
            String key = allKeys.get(i);
            int plays = playedTracksCount.get(key);
            String[] parts = key.split("\\|");
            result = result + "   " + parts[0] + " — " + parts[1] + " (" + plays + " раз)\n";
        }
        result = result + "\n";
        result = result + "Топ-10 треков по рейтингу\n";
        ArrayList<MusicTrack> top = library.getTopTracks(10);
        for (int i = 0; i < top.size(); i++) {
            result = result + "   " + (i + 1) + ". " + top.get(i).getTitle()
                    + " (" + top.get(i).getGenre() + ") рейтинг="
                    + String.format("%.1f", top.get(i).getRating()) + "\n";
        }
        result = result + "\n";
        result = result + "Средний рейтинг по жанрам\n";
        result = result + library.getAverageRatingByGenre();

        return result;
    }
}