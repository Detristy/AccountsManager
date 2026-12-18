package Main;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;

public class RecordStorage {
    private static final Type LIST_TYPE = new TypeToken<ArrayList<Record>>() {}.getType();
    private final Path filepath;
    private final Gson gson;
    public RecordStorage(String path){
        this.filepath = Paths.get(path);
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }
    public boolean saveRecordsToFile(ArrayList<Record> records){
        try {
            Path parent = filepath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            String json = gson.toJson(records);
            Files.writeString(filepath, json, StandardCharsets.UTF_8);
        }
        catch (IOException e) {
            System.out.println("Failed to save records to " + filepath + " : " + e.getMessage());
            return false;
        }
        return true;
    }
    public ArrayList<Record> loadRecords(){
        if(!Files.exists(filepath)){
            return new ArrayList<Record>();
        }
        try{
            String json = Files.readString(filepath, StandardCharsets.UTF_8);
            if(json.isEmpty()){
                return new ArrayList<Record>();
            }
            ArrayList<Record> records = gson.fromJson(json, LIST_TYPE);
            if (records == null){
                return new ArrayList<Record>();
            }
            return records;
        } catch (IOException | JsonSyntaxException e) {
            System.out.println("Failed to load records, starting with empty list: " + e.getMessage());
        }
        return new ArrayList<Record>();
    }
}
