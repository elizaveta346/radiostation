import java.util.ArrayList;

public class HitParadeProgram extends RadioProgram {
    public HitParadeProgram(String name, String genre, int durationHours) {
        super(name, "хит-парад", durationHours, genre);
    }

    //сортировка треков по жанру
    private ArrayList<MusicTrack> getSortedTracks(RadioStation station) {
        ArrayList<MusicTrack> sorted = station.getLibrary().getByGenre(genre);

        for (int i = 0; i < sorted.size() - 1; i++) {
            for (int j = 0; j < sorted.size() - 1 - i; j++) {
                if (sorted.get(j).getRating() < sorted.get(j + 1).getRating()) {
                    MusicTrack temp = sorted.get(j);
                    sorted.set(j, sorted.get(j + 1));
                    sorted.set(j + 1, temp);
                }
            }
        }
        return sorted;
    }

    //заполнение плейлиста
    @Override
    public void compose(RadioStation station) {
        playlist.clear();
        int remainingSec = durationHours * 3600;
        ArrayList<MusicTrack> sortedTracks = getSortedTracks(station);

        for (int i = 0; i < sortedTracks.size(); i++) {
            MusicTrack track = sortedTracks.get(i);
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
            //добавляем трек в плейлист
            addTrackToPlaylist(station, track);
            remainingSec -= track.getDurationSec();
        }

        fillRemainingTime(station, remainingSec);
    }
}