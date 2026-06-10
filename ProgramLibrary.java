import java.util.ArrayList;
import java.util.Random;

public class ProgramLibrary {
    private ArrayList<RadioProgram> programs;
    private Random random;

    public ProgramLibrary() {
        this.programs = new ArrayList<>();
        this.random = new Random();
        initPrograms();
    }

    //создание программы
    public void addProgram(String name, String genre, String type, int hours) {
        RadioProgram program;
        if (type.equals("по заявкам")) {
            program = new RequestProgram(name, genre, hours);
        } else {
            program = new HitParadeProgram(name, genre, hours);
        }
        programs.add(program);
    }

    public int sizeProgramLibrary() {
        return programs.size();
    }

    //шаблоны программ
    private void initPrograms() {
        addProgram("Рок-волна", "рок", "по заявкам", 2);
        addProgram("Рок-вершина", "рок", "хит-парад", 1);
        addProgram("Рок-марафон", "рок", "по заявкам", 2);
        addProgram("Поп-микс", "поп", "по заявкам", 2);
        addProgram("Поп-чарт", "поп", "хит-парад", 3);
        addProgram("Джаз-клуб", "джаз", "по заявкам", 1);
        addProgram("Классика", "классика", "хит-парад", 1);
        addProgram("Электро-микс", "электроника", "хит-парад", 1);
        addProgram("Блюз-клуб", "блюз", "хит-парад", 1);
        addProgram("Фолк-истории", "фолк", "по заявкам", 2);
        addProgram("Металл-ярость", "металл", "хит-парад", 1);
        addProgram("Рэп-баттл", "рэп", "по заявкам", 1);
    }

    //рандомный выбор программ
    public ArrayList<RadioProgram> getRandomPrograms(int K) {
        if (K > sizeProgramLibrary()) {
            K = sizeProgramLibrary();
        }
        boolean[] alreadyTaken = new boolean[sizeProgramLibrary()];
        ArrayList<RadioProgram> selected = new ArrayList<>();

        int chosen = 0;
        while (chosen < K) {
            int index = random.nextInt(sizeProgramLibrary());
            if (!alreadyTaken[index]) {
                alreadyTaken[index] = true;
                chosen += 1;

                RadioProgram original = programs.get(index);
                RadioProgram copy;
                if (original.getType().equals("по заявкам")) {
                    copy = new RequestProgram(original.getName(), original.getGenre(), original.getDurationHours());
                } else {
                    copy = new HitParadeProgram(original.getName(), original.getGenre(), original.getDurationHours());
                }
                selected.add(copy);
            }
        }
        return selected;
    }
}