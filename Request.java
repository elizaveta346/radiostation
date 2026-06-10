public class Request {
    private static int nextId = 1;
    private int id;
    private String type;
    private String value;
    private boolean fulfilled;

    public Request(String type, String value) {
        this.id = nextId++;
        this.type = type;
        this.value = value;
        this.fulfilled = false;
    }

    public int getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public boolean getFulfilled() {
        return fulfilled;
    }

    public void setFulfilled(boolean fulfilled) {
        this.fulfilled = fulfilled;
    }

    //расшифровка заявки
    public boolean matches(MusicTrack track) {
        if (type.equals("трек") && value.equals(track.getTitle())){
            return true;
        }
        if (type.equals("исполнитель") && value.equals(track.getArtist())){
            return true;
        }
        if (type.equals("автор") && value.equals(track.getAuthor())){
            return true;
        }
        if (type.equals("альбом") && value.equals(track.getAlbum())){
            return true;
        }
        return false;
    }
}