package waveshare.feng.nfctag.widget;

/**
 * Created by CD_Chen on 2018/11/27.
 */
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import android.content.Context;

public class FileService {

    public Context context;

    public FileService(Context context) {
        super();
        this.context = context;
    }

    public void saveToPhone(String fileName, String fileContent) throws Exception {

        OutputStream outputStream = context.openFileOutput(fileName, Context.MODE_PRIVATE);
        BufferedWriter bufferedWriter = new BufferedWriter(new OutputStreamWriter(outputStream));
        bufferedWriter.write(fileContent);
        bufferedWriter.close();
    }

    public String readFromPhone(String fileName) throws Exception {

        StringBuilder sBuilder = new StringBuilder();

        InputStream inputStream = context.openFileInput(fileName);
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
        String line = null;
        while ((line = bufferedReader.readLine()) != null) {
            sBuilder.append(line);
        }
        bufferedReader.close();

        return sBuilder.toString();
    }





}
