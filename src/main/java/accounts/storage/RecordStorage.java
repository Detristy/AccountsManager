package accounts.storage;

import accounts.model.Record;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.TypeAdapter;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

public class RecordStorage {
    private static final Type LIST_TYPE = new TypeToken<ArrayList<accounts.model.Record>>() {}.getType();
    private final Path filepath;
    private final Gson gson;

    public RecordStorage(String path){
        this.filepath = Paths.get(path);
        this.gson = new GsonBuilder().setPrettyPrinting().registerTypeAdapter(LocalDate.class, new TypeAdapter<LocalDate>() {
            @Override
            public void write(JsonWriter out, LocalDate date) throws IOException {
                out.value(date.toString());
            }
            @Override
            public LocalDate read(JsonReader in) throws IOException {
                return LocalDate.parse(in.nextString());
            }
        }.nullSafe()).create();
    }

    /**
     * 保存数据到 json 文件
     * @param records
     * @return
     */
    public boolean saveRecordsToFile(ArrayList<accounts.model.Record> records){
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

    /**
     * 从 json 文件加载数据
     * @return
     */
    public ArrayList<accounts.model.Record> loadRecords(){
        if(!Files.exists(filepath)){
            return new ArrayList<accounts.model.Record>();
        }
        try{
            String json = Files.readString(filepath, StandardCharsets.UTF_8);
            if(json.isBlank()){
                return new ArrayList<accounts.model.Record>();
            }
            ArrayList<accounts.model.Record> records = gson.fromJson(json, LIST_TYPE);
            if (records == null){
                return new ArrayList<accounts.model.Record>();
            }
            return records;
        } catch (IOException | JsonSyntaxException | DateTimeParseException e) {
            System.out.println("Failed to load records, starting with empty list: " + e.getMessage());
        }
        return new ArrayList<Record>();
    }
}
