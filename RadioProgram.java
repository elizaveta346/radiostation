import java.util.ArrayList;
import java.util.Random;

public abstract class RadioProgram {
    protected String name;
    protected String type;
    protected int durationHours;
    protected String genre;
    protected ArrayList<MusicTrack> playlist;

    public RadioProgram(String name, String type, int durationHours, String genre) {
        this.name = name;
        this.type = type;
        this.durationHours = durationHours;
        this.genre = genre;
        this.playlist = new ArrayList<>();
    }

    public String getName() {
        return name;
    }
    public String getType() {
        return type;
    }
    public int getDurationHours() {
        return durationHours;
    }
    public String getGenre() {
        return genre;
    }
    public ArrayList<MusicTrack> getPlaylist() {
        return playlist;
    }

    public void addTrackToPlaylist(RadioStation station, MusicTrack track) {
        playlist.add(track);
        station.addPlayedTrack(track);
    }

    //заполнение оставшегося времени программы
    protected void fillRemainingTime(RadioStation station, int remainingSec) {
        Random rand = new Random();

        while (remainingSec > 60) {
            //последний артист
            String excludeArtist;
            if (!playlist.isEmpty()) {
                excludeArtist = playlist.getLast().getArtist();
            } else {
                excludeArtist = station.getLastPlayedArtist();
            }

            MusicTrack chosen = null;
            int attempts = 0;
            ArrayList<MusicTrack> genreTracks = station.getLibrary().getByGenre(genre);

            while (chosen == null && attempts < 100) {
                MusicTrack track = genreTracks.get(rand.nextInt(genreTracks.size()));
                //проверка длительности
                boolean tooLong = track.getDurationSec() > remainingSec;
                //проверка повтора исполнителя
                boolean sameArtist = (track.getArtist().equals(excludeArtist));
                //проверка играл ли уже этот трек
                boolean alreadyInPlaylist = false;
                for (int i = 0; i < playlist.size(); i++) {
                    if (playlist.get(i).getTitle().equals(track.getTitle()) && playlist.get(i).getArtist().equals(track.getArtist())) {
                        alreadyInPlaylist = true;
                        break;
                    }
                }

                if (!tooLong && !sameArtist && !alreadyInPlaylist) {
                    chosen = track;
                }
                attempts++;
            }

            if (chosen == null){
                break;
            }

            addTrackToPlaylist(station, chosen);
            remainingSec -= chosen.getDurationSec();
        }
    }
    public abstract void compose(RadioStation station);
}