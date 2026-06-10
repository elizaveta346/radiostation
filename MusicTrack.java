public class MusicTrack {
    private String title;
    private String genre;
    private String author;
    private String artist;
    private String album;
    private int durationSec;

    private int[] dailyRequests;
    private int playCount;
    private double rating;
    private int totalDays;

    public MusicTrack(String title, String genre, String author, String artist, String album, int durationSec, int totalDays) {
        this.title = title;
        this.genre = genre;
        this.author = author;
        this.artist = artist;
        this.album = album;
        this.durationSec = durationSec;
        this.totalDays = totalDays;
        this.dailyRequests = new int[totalDays];
        this.playCount = 0;
        this.rating = 3.0;
    }

    public String getTitle() {
        return title;
    }

    public String getGenre() {
        return genre;
    }

    public String getAuthor() {
        return author;
    }

    public String getArtist() {
        return artist;
    }

    public String getAlbum() {
        return album;
    }

    public int getDurationSec() {
        return durationSec;
    }

    public double getRating() {
        return rating;
    }

    //учет проигрываний и пересчет рейтинга
    public void addPlay() {
        playCount++;
        updateRating(0);
    }

    //учет заявки и пересчет рейтинга
    public void addTodayRequest(int day) {
        if (day >= 1 && day <= totalDays) {
            dailyRequests[day - 1]++;
            updateRating(day);
        }
    }

    //расчет рейтинга
    public void updateRating(int currentDay) {
        //бонус от заявок
        double requestBonus = 0;
        if (currentDay > 0) {
            double weightedSum = 0;
            for (int i = 0; i < totalDays; i++) {
                int daysAgo = currentDay - 1 - i;
                if (daysAgo < 0) {
                    break;
                }
                double weight = Math.max(0.3, 1.0 - daysAgo * 0.2);
                weightedSum += dailyRequests[i] * weight;
            }
            requestBonus = Math.min(5.0, weightedSum * 0.8);
        }
        //бонус от проигрывания
        double playBonus = Math.min(4.0, Math.log(playCount + 1) / Math.log(2) * 1.2);

        rating = 2.0 + requestBonus + playBonus;
        if (rating > 10.0){
            rating = 10.0;
        }
    }

    public String getDurationFormatted() {
        int minutes = durationSec / 60;
        int seconds = durationSec % 60;
        String secondsStr;
        if (seconds < 10) {
            secondsStr = "0" + seconds;
        } else {
            secondsStr = Integer.toString(seconds);
        }
        return minutes + ":" + secondsStr;
    }
}