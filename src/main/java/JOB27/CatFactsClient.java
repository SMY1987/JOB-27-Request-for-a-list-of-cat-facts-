package JOB27;

import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class CatFactsClient {

    private static final String URL =
            "https://raw.githubusercontent.com/netology-code/jd-homeworks/master/http/task1/cats";

    public static void main(String[] args) {
        try {
            List<CatFact> factsWithVotes = getCatFactsWithUpvotes();
            System.out.println("Найдено фактов с голосами: " + factsWithVotes.size());
            factsWithVotes.forEach(System.out::println);
        } catch (IOException e) {
            System.err.println("Ошибка при выполнении запроса: " + e.getMessage());
        }
    }

    public static List<CatFact> getCatFactsWithUpvotes() throws IOException {
        // Создаём HTTP‑клиент с настройками таймаутов
        try (CloseableHttpClient httpClient = HttpClientBuilder.create()
                .setDefaultRequestConfig(RequestConfig.custom()
                        .setConnectTimeout(5000)
                        .setSocketTimeout(30000)
                        .setRedirectsEnabled(false)
                        .build())
                .build()) {

            // Создаём GET‑запрос
            HttpGet request = new HttpGet(URL);

            // Выполняем запрос
            try (CloseableHttpResponse response = httpClient.execute(request)) {
                // Проверяем статус ответа
                int statusCode = response.getStatusLine().getStatusCode();
                if (statusCode != 200) {
                    throw new IOException("HTTP error: " + statusCode);
                }

                // Получаем тело ответа
                String responseBody = EntityUtils.toString(response.getEntity());

                // Преобразуем JSON в список объектов
                ObjectMapper mapper = new ObjectMapper();
                CatFact[] factsArray = mapper.readValue(responseBody, CatFact[].class);
                List<CatFact> allFacts = Arrays.asList(factsArray);

                // Фильтруем факты: оставляем только те, у которых upvotes не null и > 0
                return allFacts.stream()
                        .filter(fact -> fact.getUpvotes() != null && fact.getUpvotes() > 0)
                        .collect(Collectors.toList());
            }
        }
    }
}
