/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package sample.utils;

import sample.dto.Room;

import java.io.*;
import java.util.*;

public class FileUtils {

    public static List<Room> loadRoomsFromFile(String fileName) {
        List<Room> roomList = new ArrayList<>();
        Set<String> roomIDs = new HashSet<>();
        int failed = 0;

        // Tìm file trong project folder
        File file = findFileInProject(fileName);
        if (file == null || !file.exists()) {
            System.out.println("File not found: " + fileName);
            System.out.println("Please make sure the file is in the project folder.");
            return roomList;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length != 6) {
                    failed++;
                    continue;
                }

                String id = parts[0].trim();
                String name = parts[1].trim();
                String type = parts[2].trim();
                String rateStr = parts[3].trim();
                String capStr = parts[4].trim();
                String furn = parts[5].trim();

                if (roomIDs.contains(id)) {
                    failed++;
                    continue;
                }

                try {
                    double rate = Double.parseDouble(rateStr);
                    int cap = Integer.parseInt(capStr);

                    if (rate <= 0 || cap <= 0) {
                        failed++;
                        continue;
                    }

                    Room room = new Room(id, name, type, rate, cap, furn);
                    roomList.add(room);
                    roomIDs.add(id);

                } catch (NumberFormatException e) {
                    failed++;
                }
            }

            System.out.println(roomList.size() + " rooms successfully loaded.");
            System.out.println(failed + " entries failed.");

        } catch (IOException e) {
            e.printStackTrace();
        }

        return roomList;
    }

    /**
     * Tìm file trong project folder
     */
    private static File findFileInProject(String fileName) {
        // Tìm file trong thư mục hiện tại (project root)
        File currentDir = new File(".");
        File file = new File(currentDir, fileName);
        
        if (file.exists()) {
            return file;
        }
        
        // Tìm trong thư mục src
        File srcDir = new File("src");
        if (srcDir.exists()) {
            file = new File(srcDir, fileName);
            if (file.exists()) {
                return file;
            }
        }
        
        // Tìm trong thư mục data
        File dataDir = new File("src/data");
        if (dataDir.exists()) {
            file = new File(dataDir, fileName);
            if (file.exists()) {
                return file;
            }
        }
        
        // Tìm trong thư mục gốc của project
        File projectRoot = new File(".");
        File[] files = projectRoot.listFiles();
        if (files != null) {
            for (File f : files) {
                if (f.isFile() && f.getName().equals(fileName)) {
                    return f;
                }
            }
        }
        
        return null;
    }
}
