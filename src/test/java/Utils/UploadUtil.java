package Utils;

import java.nio.file.Paths;

import com.microsoft.playwright.Locator;

public class UploadUtil {

    public static void uploadFile(Locator locator, String filePath) {

        locator.setInputFiles(Paths.get(filePath));
    }
}