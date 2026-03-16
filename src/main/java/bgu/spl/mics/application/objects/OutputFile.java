package bgu.spl.mics.application.objects;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class OutputFile {
    private final StatisticalFolder statistics;
    private final List<LandMark> landMarkList;
    private final ErrorDetails errorDetails;

    public OutputFile(StatisticalFolder statistics, List<LandMark> landMarkList) {
        this.statistics = statistics;
        this.landMarkList = landMarkList;
        this.errorDetails = null;
    }

    public OutputFile(StatisticalFolder statistics, ErrorDetails errorDetails) {
        this.statistics = statistics;
        this.landMarkList = null;
        this.errorDetails = errorDetails;
    }

    public void createOutputFile(String inputFilePath) {
        try {
            // Get the directory of the input file
            File inputFile = new File(inputFilePath);
            String inputDir = inputFile.getParent();  // Get the directory of the input file

            // Ensure the directory exists
            if (inputDir != null) {
                Files.createDirectories(Paths.get(inputDir));
            }

            String outputFilePath = inputDir + File.separator + "output_file.json";

            // Create the output file
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            String jsonOutput = gson.toJson(this);

            try (FileWriter writer = new FileWriter(outputFilePath)) {
                writer.write(jsonOutput);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to write output file", e);
        }
    }
}