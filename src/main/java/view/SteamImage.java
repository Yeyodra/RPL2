package view;

import model.Game;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * VIEW helper - ambil gambar cover dari Steam CDN berdasarkan AppID.
 */
public final class SteamImage {

    private static final String CDN = "https://cdn.akamai.steamstatic.com/steam/apps/";

    private SteamImage() {
    }

    /** Daftar URL landscape untuk sebuah game (dicoba berurutan). */
    public static String[] cardUrls(Game game) {
        String appId = game.getAppId();
        String[] utama = {
                CDN + appId + "/capsule_616x353.jpg",
                CDN + appId + "/header.jpg",
                CDN + appId + "/library_hero.jpg"
        };
        java.util.List<String> list = new java.util.ArrayList<>();
        for (String u : utama) list.add(u);
        if (game.getCoverUrl() != null && !game.getCoverUrl().isBlank()) list.add(game.getCoverUrl());
        if (game.getLibraryImageUrl() != null && !game.getLibraryImageUrl().isBlank()) list.add(game.getLibraryImageUrl());
        return list.toArray(new String[0]);
    }

    /** Download gambar pertama yang berhasil. Null jika semua gagal. */
    public static BufferedImage load(String[] urls) {
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        for (String url : urls) {
            try {
                HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                        .timeout(Duration.ofSeconds(15))
                        .header("User-Agent", "Mozilla/5.0")
                        .GET().build();
                HttpResponse<byte[]> resp = client.send(req, HttpResponse.BodyHandlers.ofByteArray());
                if (resp.statusCode() == 200 && resp.body().length > 0) {
                    BufferedImage img = ImageIO.read(new ByteArrayInputStream(resp.body()));
                    if (img != null) return img;
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }
}
