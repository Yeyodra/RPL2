package model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * MODEL - entity Hibernate untuk tabel "game".
 * Dipetakan otomatis ke tabel oleh Hibernate (hbm2ddl.auto=update).
 */
@Entity
@Table(name = "game")
public class Game {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "app_id", nullable = false)
    private String appId;          // Steam AppID -> untuk URL gambar

    @Column(nullable = false)
    private String title;

    private String genre;

    @Column(length = 2000)
    private String description;

    @Column(name = "exe_path", length = 1000)
    private String exePath;

    @Column(name = "cover_url", length = 1000)
    private String coverUrl;

    @Column(name = "library_image_url", length = 1000)
    private String libraryImageUrl;

    public Game() {
    }

    public Game(String appId, String title, String genre) {
        this.appId = appId;
        this.title = title;
        this.genre = genre;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getAppId() { return appId; }
    public void setAppId(String appId) { this.appId = appId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getExePath() { return exePath; }
    public void setExePath(String exePath) { this.exePath = exePath; }

    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }

    public String getLibraryImageUrl() { return libraryImageUrl; }
    public void setLibraryImageUrl(String libraryImageUrl) { this.libraryImageUrl = libraryImageUrl; }
}
