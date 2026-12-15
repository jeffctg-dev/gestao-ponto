package com.jeffersongomes.gestaoponto.shared.ui;

import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.scene.paint.Color;

public final class Icons {

    private static final String BLUE = "#007ad9";
    private static final String GREEN = "#28a745";
    private static final String YELLOW = "#e6b800";
    private static final String RED = "#dc3545";
    private static final String GRAY = "#6c757d";
    private static final String PURPLE = "#6610f2";

    private Icons() {
    }

    public static FontAwesomeIconView iconAdd() {
        return build(FontAwesomeIcon.PLUS, GREEN, "16");
    }

    public static FontAwesomeIconView iconEdit() {
        return build(FontAwesomeIcon.PENCIL, BLUE, "16");
    }

    public static FontAwesomeIconView iconDelete() {
        return build(FontAwesomeIcon.TRASH, RED, "16");
    }

    public static FontAwesomeIconView iconSave() {
        return build(FontAwesomeIcon.SAVE, GREEN, "16");
    }

    public static FontAwesomeIconView iconCancel() {
        return build(FontAwesomeIcon.TIMES, GRAY, "16");
    }

    public static FontAwesomeIconView iconSelectFile() {
        return build(FontAwesomeIcon.FOLDER_OPEN, YELLOW, "16");
    }

    public static FontAwesomeIconView iconDownload() {
        return build(FontAwesomeIcon.DOWNLOAD, GREEN, "16");
    }

    public static FontAwesomeIconView iconDownloadAll() {
        return build(FontAwesomeIcon.CLOUD_DOWNLOAD, BLUE, "16");
    }

    private static FontAwesomeIconView build(FontAwesomeIcon icon, String color, String size) {
        FontAwesomeIconView view = new FontAwesomeIconView(icon);
        view.setFill(Color.web(color));
        view.setSize(size);
        return view;
    }

}
