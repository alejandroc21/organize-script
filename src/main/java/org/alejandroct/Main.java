package org.alejandroct;

import java.io.*;
import java.nio.file.Files;

import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) throws IOException {
        File file = new File("/home/alejandro/Desktop");

        Map<String, List<String>> categories = new HashMap<>();

        List<String> images = List.of("png", "img", "jpeg","gif");
        List<String> docs = List.of("pdf");

        categories.put("images", images);
        categories.put("docs", docs);

        organize(file, categories);
    }


    static void organize(File file, Map<String, List<String>> categories){
        Map<String, List<String>> elements = filterElements(file, categories);
        elements.forEach((k, v)->{
            File dirName = new File(file, k);
            if(!dirName.exists()){
                createDirectory(dirName);
            }
            moveFiles(dirName, v);

        });
    }

    static Map<String, List<String>> filterElements(File file, Map<String, List<String>> categories){
        Map<String, List<String>> map = new HashMap<>();

        List<File> files = selectFiles(file);

        for(Map.Entry<String, List<String>> entry : categories.entrySet()){
            String category = entry.getKey();
            List<String> extensions = entry.getValue();

            List<File> filtered = files.stream()
                    .filter(f -> {
                        String ext = getExtension(f.getName());
                        return extensions.contains(ext);
                    }).toList();

            map.put(category, filtered.stream().map(File::toString).toList());
        }
        return map;
    }

    static List<File> selectFiles(File file){
        return Arrays.stream(Objects.requireNonNull(file.listFiles()))
                .filter(File::isFile).collect(Collectors.toList());
    }

    static void createDirectory(File dirName){
        dirName.mkdir();
    }

    static void moveFiles(File dirName, List<String> files){
        try{
            for(String file : files){
                Files.move(Paths.get(file), Paths.get(String.valueOf(dirName), getFilename(file)));
            }
        }catch (IOException ex){
            System.out.println(ex);

        }
    }

    static String getFilename(String file){
        int separator = file.lastIndexOf("/");
        return file.substring(separator+1);
    }

    static String getExtension(String filename){
        int dot = filename.lastIndexOf(".");
        return filename.substring(dot+1);
    }


}