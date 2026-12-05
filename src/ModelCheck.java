import com.unpri.charactermanager.model.Character;
import com.unpri.charactermanager.model.CharacterManager;
import com.unpri.charactermanager.model.CharacterType;

import java.util.ArrayList;

public class ModelCheck {

    public static void main(String[] args) {
        System.out.println("=== MULAI PENGUJIAN MODEL MANAGER ===");

        // 1. Uji Constructor & Perhitungan Statistik Otomatis
        Character c1 = new Character("Arjuna", CharacterType.WARRIOR, 5);
        check(c1.getName().equals("Arjuna"), "Nama karakter harus Arjuna");
        check(c1.getType() == CharacterType.WARRIOR, "Tipe karakter harus WARRIOR");
        check(c1.getLevel() == 5, "Level awal harus 5");
        check(c1.getHitPoints() == 150, "HP level 5 seharusnya 150");
        check(c1.getAttackPower() == 35, "Attack level 5 seharusnya 35");
        check(c1.getMana() == 0, "Mana default seharusnya 0");
        check(c1.isAlive(), "Karakter dengan HP > 0 harus hidup (isAlive = true)");
        check(c1.toString().contains("mana=0"), "Output toString() harus memuat atribut mana");

        Character c2 = new Character(101, "Merlin", CharacterType.MAGE, 8, 120, 60);
        check(c2.getId() == 101, "ID dari constructor 2 seharusnya 101");
        check(c2.getHitPoints() == 120 && c2.getAttackPower() == 60, "Statistik dari DB tidak sesuai");
        System.out.println("[OK] 1. Constructor, statistik otomatis, & toString() berhasil: " + c1);

        // 2. Uji Setter & Validasi (setMana & setLevel)
        c1.setMana(50);
        check(c1.getMana() == 50, "Mana seharusnya berubah menjadi 50");
        c1.setMana(-10); // Harus ditolak dan nilai tetap 50
        check(c1.getMana() == 50, "Mana negatif seharusnya ditolak dan nilai tetap 50");

        c1.setLevel(10); // Level naik ke 10 -> HP = 200, Attack = 60
        check(c1.getLevel() == 10, "Level seharusnya berubah menjadi 10");
        check(c1.getHitPoints() == 200, "HP setelah naik ke level 10 seharusnya 200");
        check(c1.getAttackPower() == 60, "Attack setelah naik ke level 10 seharusnya 60");

        boolean invalidLevelBlocked = false;
        try {
            c1.setLevel(0);
        } catch (IllegalArgumentException e) {
            invalidLevelBlocked = true;
        }
        check(invalidLevelBlocked, "setLevel(0) seharusnya melempar IllegalArgumentException");
        System.out.println("[OK] 2. Setter & validasi mana/level berhasil.");

        // 3. Uji Tambah Data & Pencegahan Duplikat di CharacterManager
        CharacterManager manager = new CharacterManager();
        Character c3 = new Character("Legolas", CharacterType.ARCHER, 6);
        Character c4 = new Character("Ayu", CharacterType.HEALER, 4);
        Character c5 = new Character("Nemo", CharacterType.MARLIN, 2);
        Character duplicate = new Character("Arjuna", CharacterType.WARRIOR, 1);

        check(manager.addCharacter(c1), "Gagal menambahkan Arjuna");
        check(manager.addCharacter(c2), "Gagal menambahkan Merlin");
        check(manager.addCharacter(c3), "Gagal menambahkan Legolas");
        check(manager.addCharacter(c4), "Gagal menambahkan Ayu");
        check(manager.addCharacter(c5), "Gagal menambahkan Nemo");
        check(!manager.addCharacter(duplicate), "Karakter duplikat (Arjuna) seharusnya ditolak");
        check(manager.getTotalCharacters() == 5, "Total karakter seharusnya 5");
        System.out.println("[OK] 3. Tambah data & cek duplikat berhasil. Total: " + manager.getTotalCharacters());

        // 4. Uji Pencarian, Filter Tipe, & Statistik Koleksi
        Character found = manager.findByName("Merlin");
        check(found != null && found.getType() == CharacterType.MAGE, "Pencarian Merlin gagal");
        check(manager.findByName("TidakAda") == null, "Pencarian nama fiktif harus null");
        check(manager.isNameTaken("Arjuna"), "isNameTaken('Arjuna') seharusnya true");

        ArrayList<Character> mages = manager.findByType(CharacterType.MAGE);
        check(mages.size() == 1 && mages.get(0).getName().equals("Merlin"), "Filter tipe MAGE gagal");

        Character strongest = manager.findStrongest();
        check(strongest != null && strongest.getAttackPower() == 60, "Karakter terkuat seharusnya memiliki attack 60");

        // Rata-rata level: (10 + 8 + 6 + 4 + 2) / 5 = 6.0
        check(Math.abs(manager.getAverageLevel() - 6.0) < 0.001, "Rata-rata level seharusnya 6.0");
        System.out.println("[OK] 4. Pencarian, filter tipe, terkuat (" + strongest.getName() + "), & rata-rata level (" + manager.getAverageLevel() + ") berhasil.");

        // 5. Uji Hapus Data (removeCharacter berdasarkan nama)
        check(manager.removeCharacter("Nemo"), "Gagal menghapus Nemo");
        check(!manager.removeCharacter("Nemo"), "Hapus ulang Nemo yang sudah terhapus seharusnya false");
        check(manager.getTotalCharacters() == 4, "Total karakter setelah hapus seharusnya 4");
        check(manager.getAllCharacters().size() == 4, "getAllCharacters() harus mengembalikan 4 data");
        System.out.println("[OK] 5. Hapus data berhasil. Sisa karakter: " + manager.getTotalCharacters());

        System.out.println("=== SEMUA PENGUJIAN MODEL BERHASIL ===");
    }

    private static void check(boolean condition, String errorMessage) {
        assert condition : errorMessage;
        if (!condition) {
            throw new AssertionError(errorMessage);
        }
    }
}