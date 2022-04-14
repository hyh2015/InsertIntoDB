import java.util.ArrayList;

public class Test {
    public static void main(String[] args) {
        ArrayList<Integer> list = new ArrayList<>();
        list.add(1);
        list.add(2);
        list.add(3);
        list.add(4);
        list.add(5);
        StringBuilder sb = new StringBuilder("INSERT INTO AAA(");
        for (int i = 0; i < list.size(); i++) {
            sb.append(list.get(i));
            if (i != list.size() - 1) {
                sb.append(", ");
            } else {
                sb.append(") VALUSE (");
            }
        }

        for (int i = 0; i < list.size(); i++) {
            if (i != list.size() - 1) {
                sb.append("?, ");
            } else {
                sb.append("?)");
            }
        }
        System.out.println(sb);
    }
}
