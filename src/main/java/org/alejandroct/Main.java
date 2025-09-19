package org.alejandroct;

import java.io.*;
import java.nio.file.Files;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class Main {

    static Logger log = Logger.getLogger(Main.class.getSimpleName());

    public static void main(String[] args) throws IOException {
        File file = new File("/home/alejandro/Desktop");

        Map<String, List<String>> categories = new HashMap<>();

        List<String> images = List.of("png", "img", "jpeg","gif","jpg");
        List<String> docs = List.of("pdf");

        categories.put("images", images);
        categories.put("docs", docs);

        organize(file, categories);
    }

    static void loadProperties(){
        Properties properties = new Properties();

    }


    static void organize(File file, Map<String, List<String>> categories){
        Map<String, List<File>> elements = filterElements(file, categories);
        elements.forEach((k, v)->{
            File dirName = new File(file, k);
            if(!dirName.exists()){
                dirName.mkdir();
            }
            moveFiles(dirName, v);

        });
    }

    static Map<String, List<File>> filterElements(File file, Map<String, List<String>> categories){
        Map<String, List<File>> map = new HashMap<>();

        List<File> files = selectFiles(file);

        for(Map.Entry<String, List<String>> entry : categories.entrySet()){
            String category = entry.getKey();
            List<String> extensions = entry.getValue();

            List<File> filtered = files.stream()
                    .filter(f -> {
                        String ext = getExtension(f.getName());
                        return extensions.contains(ext);
                    }).toList();

            map.put(category, filtered.stream().toList());
        }
        return map;
    }

    static List<File> selectFiles(File file){
        return Arrays.stream(Objects.requireNonNull(file.listFiles()))
                .filter(File::isFile).collect(Collectors.toList());
    }

    static void moveFiles(File dirName, List<File> files){
        try{
            for(File file : files){
                Files.move(file.toPath(), dirName.toPath().resolve(file.getName()));
                log.log(Level.FINE, "saved "+file);
            }
        }catch (IOException ex){
            log.warning(Arrays.toString(ex.getStackTrace()));

        }
    }

    static String getExtension(String filename){
        int dot = filename.lastIndexOf(".");
        return filename.substring(dot+1);
    }


}