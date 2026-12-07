package sk.football.tools;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public final class FootballDataClient {
    private static final String Url  = "https://api.football-data.org/v4";
    private static final long MIN_INTERVAL_MS = 6_500; // 6,5 seconds;

    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();
    private final String token;
    private long lastCallAt = 0;

    public FootballDataClient(String token){
        this.token = token;
    }

    private void pause(){
        long wait = MIN_INTERVAL_MS - (System.currentTimeMillis() - lastCallAt);
        if(wait > 0){
            try {
                Thread.sleep(wait);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

        }
        lastCallAt = System.currentTimeMillis();
    }

    public JsonNode get(String path){
        for(int attemp = 1; attemp <= 3; attemp++){
            pause();
            HttpRequest request = HttpRequest.newBuilder(URI.create(Url + path))
                    .header("X-Auth-Token", token)
                    .GET()
                    .build();
            try {
                HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
                int status = response.statusCode();
                if(status == 200){
                    return mapper.readTree(response.body());
                }
                if(status == 429){
                    System.err.println("limit požiadaviek, čakáme 60 sekúndlimit požiadaviek, čakáme 60 sekúnd...");
                    Thread.sleep(60_000);
                    continue;
                } 
                if(status == 403 || status == 404){
                    System.err.println("preskočené " + path + " (HTTP " + status + ": nedostupné vo vašom tarife)");
                    return null;
                }
                throw new IllegalStateException("HTTP " + status + " pre " + path + ": " + response.body());
            } catch (IOException e) {
                throw new IllegalStateException("Chyba siete: " + e.getMessage(), e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Žiadosť bola prerušená", e);
            }
        }
        throw new IllegalStateException("Nepodarilo sa získať " + path + " z football-data.org po 3 pokusoch.");
    }
}
