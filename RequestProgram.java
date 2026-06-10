import java.util.ArrayList;

public class RequestProgram extends RadioProgram {
    public RequestProgram(String name, String genre, int durationHours) {
        super(name, "по заявкам", durationHours, genre);
    }

    //поиск лучшего трека
    private MusicTrack findBestTrack(RadioStation station, int remainingSec, ArrayList<Request> pending) {
        MusicTrack best = null;
        int bestScore = -1;
        ArrayList<MusicTrack> genreTracks = station.getLibrary().getByGenre(genre);

        for (int i = 0; i < genreTracks.size(); i++) {
            MusicTrack track = genreTracks.get(i);
            //проверка на длительность
            if (track.getDurationSec() > remainingSec) {
                continue;
            }
            //проверка на повтор в программе
            boolean alreadyUsed = false;
            for (int j = 0; j < playlist.size(); j++) {
                MusicTrack existing = playlist.get(j);
                if (existing.getTitle().equals(track.getTitle()) && existing.getArtist().equals(track.getArtist())) {
                    alreadyUsed = true;
                    break;
                }
            }
            if (alreadyUsed) {
                continue;
            }
            //проверка повтора исполнителя
            if (!playlist.isEmpty()) {
                MusicTrack last = playlist.getLast();
                if (last.getArtist().equals(track.getArtist())) {
                    continue;
                }
            } else {
                if (station.getLastPlayedArtist() != null && station.getLastPlayedArtist().equals(track.getArtist())) {
                    continue;
                }
            }
            int score = 0;
            ArrayList<String> matchedTypes = new ArrayList<>();
            for (int j = 0; j < pending.size(); j++) {
                Request req = pending.get(j);
                if (req.matches(track)) {
                    if (req.getType().equals("трек")) {
                        score += 3;
                    } else if (req.getType().equals("исполнитель")) {
                        score += 2;
                    } else if (req.getType().equals("автор")) {
                        score += 2;
                    } else if (req.getType().equals("альбом")) {
                        score += 1;
                    }
                    if (!matchedTypes.contains(req.getType())) {
                        matchedTypes.add(req.getType());
                    }
                }
            }
            score = score + matchedTypes.size();

            if (score > bestScore) {
                bestScore = score;
                best = track;
            }
        }
        return best;
    }

    //закрыть выполненные заявки
    private void closeFulfilledRequests(RadioStation station, MusicTrack track, ArrayList<Request> pending) {
        for (int i = 0; i < pending.size(); i++) {
            Request req = pending.get(i);
            if (req.matches(track)) {
                station.fulfillRequest(req);
            }
        }
    }

    //составление плейлиста
    @Override
    public void compose(RadioStation station) {
        playlist.clear();
        int remainingSec = durationHours * 3600;
        ArrayList<Request> pending = station.getPendingRequests();

        if (!pending.isEmpty()) {
            while (remainingSec > 60 && !pending.isEmpty()) {
                MusicTrack best = findBestTrack(station, remainingSec, pending);
                if (best == null) {
                    break;
                }
                addTrackToPlaylist(station, best);
                remainingSec -= best.getDurationSec();
                closeFulfilledRequests(station, best, pending);
                pending = station.getPendingRequests();
            }
        }
        fillRemainingTime(station, remainingSec);
    }
}