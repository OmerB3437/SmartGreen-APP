package SMARTGREEN.app;

import SMARTGREEN.console.ConsoleMenu;

/**
 * SMARTGREEN uygulamasının ana giriş noktası.
 * Kullanıcıyı karşılar ve doğrudan interaktif konsol menüsünü başlatır.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("===========================================");
        System.out.println("      SMARTGREEN SERASINA HOŞ GELDİNİZ     ");
        System.out.println("    Lütfen yapmak istediğiniz işlemi seçin ");
        System.out.println("===========================================");

        ConsoleMenu.main(args);
    }
}