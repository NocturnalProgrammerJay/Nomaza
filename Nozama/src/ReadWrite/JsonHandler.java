package ReadWrite;



import java.io.*;
import java.nio.charset.StandardCharsets;
import ReadWrite.Json.JSONArray;
import ReadWrite.Json.parser.JSONParser;
import ReadWrite.Json.parser.ParseException;

public class JsonHandler
{
    JSONParser jsonParser = new JSONParser();

    /**
     * This method reads a JSON file and returns a JSONArray representing the data from the file
     * @return JSONArray representing JSON file
     * @author Jordan Diaz
     * */
    public JSONArray getJSONArrayFromJson(String filename)
    {
        try (Reader reader = new InputStreamReader(new FileInputStream(filename), StandardCharsets.UTF_8))
        {
            Object obj = jsonParser.parse(reader);

            JSONArray data = (JSONArray) obj;

            return data;
        }
        catch (FileNotFoundException e)
        {
            throw new RuntimeException(e);
        }
        catch (IOException e)
        {
            throw new RuntimeException(e);
        }
        catch (ParseException e)
        {
            throw new RuntimeException(e);
        }

    }

    /**
     * This method writes a JSONArray into to a given Json file completely overriding what was previously written
     * @author Jordan Diaz
     * */
    public void writeToJson(String filename, JSONArray data)
    {
        try (Writer file = new OutputStreamWriter(new FileOutputStream(filename), StandardCharsets.UTF_8))
        {
            file.write(format(data.toJSONString()));
        }
        catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }

    /** Adds line breaks and tabs around the data, but never inside someone's text. */
    static String format(String json)
    {
        StringBuilder out = new StringBuilder();
        String tabs = "";
        boolean inText = false;
        for (int i = 0; i < json.length(); i++)
        {
            char c = json.charAt(i);
            if (inText)
            {
                out.append(c);
                if (c == '\\')
                    out.append(json.charAt(++i));
                else if (c == '"')
                    inText = false;
            }
            else if (c == '[' || c == '{')
                out.append(c).append('\n').append(tabs += "\t");
            else if (c == ']' || c == '}')
                out.append('\n').append(tabs = tabs.substring(1)).append(c);
            else if (c == ',')
                out.append(c).append('\n').append(tabs);
            else
            {
                inText = c == '"';
                out.append(c);
            }
        }
        return out.toString();
    }
}
