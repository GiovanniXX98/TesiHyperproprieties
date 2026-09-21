import it.univr.tesi.programs.programs;
import it.univr.tesi.domain.antisimmetria.Taskbuggy;

public class Test {
    public static void main(String[] args) {
        Taskbuggy t1 = new Taskbuggy(1, true);
        Taskbuggy t2 = new Taskbuggy(2, true);
        programs.compare(t1, t2);
    }
}
