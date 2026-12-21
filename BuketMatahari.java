import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.*;
import java.io.File;
import java.nio.file.*;
import java.util.*;
import java.util.List;

public class BuketMatahari extends JPanel {
    static final int W = 540, H = 960;
    static final double SIKLUS = 17;
    final List<float[]> titik = new ArrayList<>();   // x,y,z,r,g,b,acak
    final Random acak = new Random(7);
    final BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
    final int[] pix = ((DataBufferInt) img.getRaster().getDataBuffer()).getData();
    final float[] zbuf = new float[W * H];
    List<String> kode;

    BuketMatahari() {
        try { kode = Files.readAllLines(Path.of("BuketMatahari.java")); }
        catch (Exception e) { kode = List.of("// buket bunga matahari untukmu"); }
        buatPembungkus();
        buatDaun();
        buatBunga();
        buatPita();
    }

    void tambah(double x, double y, double z, int r, int g, int b, double terang) {
        double k = terang * (0.92 + acak.nextDouble() * 0.16);
        titik.add(new float[]{(float) x, (float) y, (float) z,
            (float) Math.min(255, r * k), (float) Math.min(255, g * k), (float) Math.min(255, b * k),
            acak.nextFloat()});
    }

    void buatPembungkus() {
        for (int i = 0; i < 70000; i++) {
            double a = acak.nextDouble() * Math.PI * 2, t = acak.nextDouble();
            boolean luar = i % 3 != 0;
            double lipat = Math.sin(a * 22);
            double r = 0.2 + (luar ? 1.4 : 1.3) * t * (1 + 0.04 * lipat);
            double y = -1.6 + t * (2.05 + 0.3 * Math.abs(Math.sin(a * 4 + (luar ? 0 : 1))));
            double terang = 0.82 + 0.18 * lipat + (t > 0.96 ? 0.2 : 0);
            if (luar) tambah(r * Math.cos(a), y, r * Math.sin(a), 205, 172, 134, terang); // coklat muda
            else      tambah(r * Math.cos(a), y, r * Math.sin(a), 242, 228, 200, terang); // cream
        }
        for (int i = 0; i < 12000; i++) {            // bagian bawah buket
            double a = acak.nextDouble() * Math.PI * 2, t = acak.nextDouble();
            double r = 0.2 + 0.45 * t * (1 + 0.08 * Math.sin(a * 14));
            tambah(r * Math.cos(a), -1.6 - t * 0.7, r * Math.sin(a), 214, 184, 147,
                   0.85 + 0.15 * Math.sin(a * 14));
        }
    }

    void buatDaun() {
        for (int i = 0; i < 26000; i++) {
            double a = acak.nextDouble() * Math.PI * 2, c = acak.nextDouble();
            double s = Math.sqrt(1 - c * c), R = 1.05 + acak.nextDouble() * 0.12;
            tambah(R * s * Math.cos(a), 0.4 + R * c * 0.85, R * s * Math.sin(a), 52, 110, 45,
                   0.55 + 0.45 * acak.nextDouble());
        }
    }

    void buatBunga() {
        int n = 17;
        for (int k = 0; k < n; k++) {
            double c = 1 - (k + 0.3) / n * 0.82, s = Math.sqrt(1 - c * c), a = k * 2.39996;
            double[] d = {s * Math.cos(a), c, s * Math.sin(a)};           // arah hadap bunga
            double[] u = {-Math.sin(a), 0, Math.cos(a)};
            double[] v = {d[1] * u[2] - d[2] * u[1], d[2] * u[0] - d[0] * u[2], d[0] * u[1] - d[1] * u[0]};
            double[] o = {d[0] * 1.3, 0.45 + d[1] * 1.15, d[2] * 1.3};
            double terang = 0.82 + 0.25 * c;
            for (int lapis = 0; lapis < 2; lapis++)
                for (int p = 0; p < 18; p++) {
                    double sudut = (p + lapis * 0.5) / 18 * Math.PI * 2;
                    for (int i = 0; i < 170; i++) {
                        double t = acak.nextDouble(), sisi = acak.nextDouble() * 2 - 1;
                        double jauh = 0.15 + t * (0.36 - lapis * 0.05);
                        double lebar = sisi * 0.065 * Math.sin(Math.PI * Math.min(0.97, t * 0.85 + 0.1));
                        double angkat = lapis * 0.035 + 0.1 * t * t - 0.02 * Math.abs(sisi);
                        double x = Math.cos(sudut) * jauh - Math.sin(sudut) * lebar;
                        double y = Math.sin(sudut) * jauh + Math.cos(sudut) * lebar;
                        double garis = Math.abs(sisi) < 0.12 ? 0.82 : 1;
                        tambah(o[0] + u[0] * x + v[0] * y + d[0] * angkat,
                               o[1] + u[1] * x + v[1] * y + d[1] * angkat,
                               o[2] + u[2] * x + v[2] * y + d[2] * angkat,
                               255, (int) (150 + 75 * t + lapis * 15), 15, terang * garis);
                    }
                }
            for (int i = 0; i < 1500; i++) {          // biji di tengah bunga
                double r = 0.19 * Math.sqrt(i / 1500.0), g = i * 2.39996;
                double x = r * Math.cos(g), y = r * Math.sin(g);
                double h = 0.09 * (1 - r * r / 0.0361) + 0.03;
                boolean tepi = r > 0.14;
                tambah(o[0] + u[0] * x + v[0] * y + d[0] * h,
                       o[1] + u[1] * x + v[1] * y + d[1] * h,
                       o[2] + u[2] * x + v[2] * y + d[2] * h,
                       tepi ? 150 : 90, tepi ? 90 : 52, 25, terang * (i % 7 < 3 ? 1.25 : 0.85));
            }
        }
    }

    void buatPita() {
        for (int i = 0; i < 9000; i++) {
            double t = acak.nextDouble() * Math.PI * 2, w = acak.nextDouble() * 0.1;
            tambah(0.27 * Math.cos(t), -1.62 + w, 0.27 * Math.sin(t), 255, 248, 232, 1);
            double sisi = i % 2 == 0 ? 1 : -1;        // simpul pita
            tambah(sisi * (0.25 - 0.25 * Math.cos(t)), -1.57 + 0.14 * Math.sin(t) + w * 0.7, 0.31,
                   255, 248, 232, 0.95);
            double p = acak.nextDouble();             // ekor pita
            tambah(sisi * (0.05 + 0.3 * p) + w, -1.57 - 0.6 * p, 0.32 + 0.2 * p, 248, 236, 214, 1);
        }
    }

    static double batas(double x) { return Math.max(0, Math.min(1, x)); }
    static double halus(double x) { x = batas(x); return x * x * (3 - 2 * x); }

    static double[] kupu(double t) {
        return new double[]{1.7 * Math.cos(t * 1.5), -0.8 + 2.4 * halus(t / 4) + 0.2 * Math.sin(t * 3),
                            1.3 * Math.sin(t * 1.5)};
    }

    void gambar(double x, double y, double z, int warna, double putar, double zoom, int ukuran) {
        double x1 = x * Math.cos(putar) + z * Math.sin(putar);
        double z1 = -x * Math.sin(putar) + z * Math.cos(putar);
        double miring = 0.42;
        double y2 = y * Math.cos(miring) - z1 * Math.sin(miring);
        double z2 = y * Math.sin(miring) + z1 * Math.cos(miring);
        double jarak = 8 - z2, skala = 1100 * zoom / jarak;
        int sx = (int) (W / 2 + x1 * skala);
        int sy = (int) (360 - (y2 - 0.45 * (zoom - 1) / 1.4) * skala);
        int s = (int) Math.round(ukuran * Math.max(1, zoom * 0.9));
        for (int j = sy; j < sy + s; j++)
            for (int i = sx; i < sx + s; i++) {
                if (i < 0 || j < 0 || i >= W || j >= H) continue;
                int id = j * W + i;
                if (jarak < zbuf[id]) { zbuf[id] = (float) jarak; pix[id] = warna; }
            }
    }

    void render(double waktu) {
        double t = waktu % SIKLUS;
        Arrays.fill(pix, 0);
        Arrays.fill(zbuf, Float.MAX_VALUE);
        double putar = t * 0.45;
        double zoom = 1 + 1.4 * (halus((t - 6) / 2.5) - halus((t - 11) / 2.5));
        for (float[] p : titik) {
            double tinggi = batas((p[1] + 2.3) / 4.2);
            double mulai = tinggi * 3.2 + p[6] * 0.4;
            double muncul = halus((t - mulai) / 0.9);
            double pergi = halus((t - 14 - (1 - tinggi) * 1.8 - p[6] * 0.3) / 0.8);
            if (muncul <= 0 || pergi >= 1) continue;
            double[] a = kupu(muncul < 1 ? mulai : t);
            double f = muncul < 1 ? 1 - muncul : pergi;
            double sebar = f * (p[6] - 0.5) * 1.2;
            int warna = ((int) p[3] << 16) | ((int) p[4] << 8) | (int) p[5];
            gambar(p[0] + (a[0] - p[0]) * f + sebar, p[1] + (a[1] - p[1]) * f + sebar,
                   p[2] + (a[2] - p[2]) * f - sebar, warna, putar, zoom, 2);
        }
        double[] k = kupu(t);                          // kupu-kupu biru
        double kepak = Math.abs(Math.sin(t * 9)) * 0.8 + 0.2;
        for (double a = 0; a < Math.PI * 2; a += 0.04)
            for (double r = 0; r <= 1; r += 0.07) {
                double lx = Math.abs(Math.sin(a)) * r * (a < Math.PI ? 1 : -1);
                double bentuk = 0.22 + 0.1 * Math.cos(2 * a);
                int warna = r > 0.85 ? 0x102a66 : r > 0.5 ? 0x2f8cff : 0x8fd0ff;
                gambar(k[0] + lx * bentuk * kepak, k[1] + Math.cos(a) * r * bentuk,
                       k[2] + Math.abs(lx) * bentuk * (1 - kepak), warna, putar, zoom, 2);
            }
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 720, W, H - 720);
        g.setClip(0, 720, W, H - 720);
        g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        g.setColor(new Color(215, 205, 190));
        double baris = waktu * 4;
        for (int i = 0; i < 18; i++) {
            int n = ((int) baris + i) % kode.size();
            int y = 736 + i * 14 - (int) ((baris % 1) * 14);
            g.drawString(String.format("%3d  %s", n + 1, kode.get(n)), 12, y);
        }
        g.dispose();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        double s = Math.min(getWidth() / (double) W, getHeight() / (double) H);
        int w = (int) (W * s), h = (int) (H * s);
        g.drawImage(img, (getWidth() - w) / 2, (getHeight() - h) / 2, w, h, null);
    }

    public static void main(String[] args) throws Exception {
        BuketMatahari panel = new BuketMatahari();
        if (args.length == 2) {                        // simpan foto: detik namafile.png
            panel.render(Double.parseDouble(args[0]));
            ImageIO.write(panel.img, "png", new File(args[1]));
            return;
        }
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Buket Bunga Matahari");
            int tinggi = Math.min(H, Toolkit.getDefaultToolkit().getScreenSize().height - 100);
            panel.setPreferredSize(new Dimension(tinggi * W / H, tinggi));
            panel.setBackground(Color.BLACK);
            f.add(panel);
            f.pack();
            f.setLocationRelativeTo(null);
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setVisible(true);
            long awal = System.currentTimeMillis();
            new javax.swing.Timer(33, e -> {
                panel.render((System.currentTimeMillis() - awal) / 1000.0);
                panel.repaint();
            }).start();
        });
    }
}
