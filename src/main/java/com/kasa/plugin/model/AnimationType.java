package com.kasa.plugin.model;

/**
 * Kasa açılırken oynatılacak animasyon tipleri.
 * Menüden tıklanarak sırayla değiştirilebilir (döngüsel).
 */
public enum AnimationType {

    NORMAL("§7Normal", "Basit parıltı efekti"),
    ALEV("§6Alevli", "Kasanın etrafında alev ve duman yükselir"),
    YILDIZ("§bYıldız Yağmuru", "Kasanın üzerine parlayan yıldız parçacıkları düşer"),
    PATLAMA("§cPatlama", "Görsel patlama efekti ile açılır (blok hasarı vermez)");

    private final String gorunenIsim;
    private final String aciklama;

    AnimationType(String gorunenIsim, String aciklama) {
        this.gorunenIsim = gorunenIsim;
        this.aciklama = aciklama;
    }

    public String getGorunenIsim() {
        return gorunenIsim;
    }

    public String getAciklama() {
        return aciklama;
    }

    public AnimationType sonraki() {
        AnimationType[] degerler = values();
        int index = (this.ordinal() + 1) % degerler.length;
        return degerler[index];
    }
}
