class GeneratedProgram {
    public static void main(String[] args) {
        int n = 5;
        int total = 0;
        int i = 1;
        while ((i <= n)) {
            total = (total + i);
            i = (i + 1);
        }
        System.out.println(total);
        if ((total > 10)) {
            System.out.println(1);
        } else {
            System.out.println(0);
        }
    }
}

