import logika.Hra;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Hra hra = new Hra();
        Scanner scanner = new Scanner(System.in);

        System.out.println("Vitej ve hre Zachrana princezny na hrade!");
        System.out.println("Napis 'napoveda', pokud nevis, jake prikazy muzes pouzit.");
        System.out.println(hra.vypisAktualniLokalitu());

        while (!hra.isKonecHry()) {
            System.out.print("\n> ");
            String radek = scanner.nextLine();
            String odpoved = hra.zpracujPrikaz(radek);
            System.out.println(odpoved);
        }

        if (hra.isVyhra()) {
            System.out.println("\nGratuluji, vyhral jsi hru!");
        } else {
            System.out.println("\nHra skoncila.");
        }

        scanner.close();
    }
}