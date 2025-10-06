package io.github.guiritter.file_line_differ;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import static java.nio.file.StandardOpenOption.CREATE;
import static java.nio.file.StandardOpenOption.TRUNCATE_EXISTING;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import javax.swing.JFileChooser;
import static javax.swing.JFileChooser.APPROVE_OPTION;
import static javax.swing.JFileChooser.FILES_ONLY;

public final class FileLineDiffer {

    private static String line;

    public static final void addLine(BufferedReader reader, List<String> list) throws IOException {
        while ((line = reader.readLine()) != null) {
            if (!list.contains(line)) {
                list.add(line);
            }
        }
    }

    public static void main(String args[]) throws IOException {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(FILES_ONLY);
        chooser.setDialogTitle("Choose the first file");
        if (chooser.showOpenDialog(null) != APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (file == null) {
            return;
        }
        String fileNameAlpha = file.getName();
        BufferedReader readerAlpha = Files.newBufferedReader(file.toPath());
        chooser.setDialogTitle("Choose the second file");
        if (chooser.showOpenDialog(null) != APPROVE_OPTION) {
            return;
        }
        file = chooser.getSelectedFile();
        if (file == null) {
            return;
        }
        String fileNameBravo = file.getName();
        BufferedReader readerBravo = Files.newBufferedReader(file.toPath());
        chooser.setDialogTitle(null);
        if (chooser.showSaveDialog(null) != APPROVE_OPTION) {
            return;
        }
        file = chooser.getSelectedFile();
        if (file == null) {
            return;
        }
        try (BufferedWriter writer = Files.newBufferedWriter(
         file.toPath(), CREATE, TRUNCATE_EXISTING)) {
            List<String> linesAlpha = new LinkedList<>();
            List<String> linesBravo = new LinkedList<>();
            {
                FileLineDiffer.addLine(readerAlpha, linesAlpha);
                readerAlpha.close();
                FileLineDiffer.addLine(readerBravo, linesBravo);
                readerBravo.close();
            }
            Collections.sort(linesAlpha);
            Collections.sort(linesBravo);
            int indexAlpha = 0;
            int indexBravo = 0;
            List<String> linesOnlyAlpha = new LinkedList<>();
            List<String> linesOnlyBravo = new LinkedList<>();
            int compare;
            while ((indexAlpha < linesAlpha.size()) || (indexBravo < linesBravo.size())) {
                if (indexAlpha == linesAlpha.size()) {
                    linesOnlyBravo.add(linesBravo.get(indexBravo));
                    indexBravo++;
                } else if (indexBravo == linesBravo.size()) {
                    linesOnlyAlpha.add(linesAlpha.get(indexAlpha));
                    indexAlpha++;
                } else {
                    compare = linesAlpha.get(indexAlpha).compareToIgnoreCase(linesBravo.get(indexBravo));
                    if (compare < 0) {
                        linesOnlyAlpha.add(linesAlpha.get(indexAlpha));
                        indexAlpha++;
                    } else if (compare > 0) {
                        linesOnlyBravo.add(linesBravo.get(indexBravo));
                        indexBravo++;
                    } else {
                        indexAlpha++;
                        indexBravo++;
                    }
                }
            }
            if (linesOnlyAlpha.isEmpty()) {
                writer.write("no lines only in " + fileNameAlpha + "\n\n");
            } else {
                writer.write("lines only in " + fileNameAlpha + ":\n\n");
                for (String line : linesOnlyAlpha) {
                    writer.write(line);
                    writer.write("\n");
                }
                writer.write("\n");
            }
            if (linesOnlyBravo.isEmpty()) {
                writer.write("no lines only in " + fileNameBravo + "\n\n");
            } else {
                writer.write("lines only in " + fileNameBravo + ":\n\n");
                for (String line : linesOnlyBravo) {
                    writer.write(line);
                    writer.write("\n");
                }
                writer.write("\n");
            }
            writer.flush();
        }
    }
}
