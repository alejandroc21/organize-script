package org.alejandroct;

import java.io.*;
import java.nio.file.Files;

import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class Main {

    static Logger log = Logger.getLogger(Main.class.getSimpleName());
    public static void main(String[] args) throws IOException {
        File file = new File("/home/alejandro/Desktop");

//        Map<String, List<String>> categories = loadProperties("config.properties");
        Map<String, List<String>> categories = new HashMap<>();

        List<String> images = List.of("png", "img", "jpeg","gif");
        List<String> docs = List.of("pdf");

        categories.put("images", images);
        categories.put("docs", docs);

        organize(file, categories);
    }

    static Map<String, List<String>> loadProperties(String path) throws IOException {
        Properties properties = new Properties();

        try(InputStream inputStream = Main.class.getResourceAsStream("/"+path)){
            properties.load(inputStream);
        }

        Map<String, List<String>> categories = new HashMap<>();
        for( String key : properties.stringPropertyNames()){
            String[] values = properties.getProperty(key).split(",");
            categories.put(key, List.of(values));
        }

        return categories;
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
                Files.move(
                        file.toPath(),
                        dirName.toPath().resolve(file.getName()),
                        StandardCopyOption.ATOMIC_MOVE
                );
                log.info("saved: "+ file);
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