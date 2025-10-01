package com.Egresados.backend_p.e.Utils.Encuestas;

import com.Egresados.backend_p.e.Utils.Encuestas.Model.EgresadosSurvey;
import com.Egresados.backend_p.e.Utils.Encuestas.Model.EmpleadoresSurvey;
import com.Egresados.backend_p.e.Utils.Encuestas.Repository.EgresadosSurveyRepository;
import com.Egresados.backend_p.e.Utils.Encuestas.Repository.EmpleadoresSurveyRepository;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

@Service
public class LimeSurveyService {
    private static final Logger log = LoggerFactory.getLogger(LimeSurveyService.class);

    @Value("${limesurvey.api.url}")
    private String API_URL;
    @Value("${limesurvey.api.username}")
    private String USERNAME;
    @Value("${limesurvey.api.password}")
    private String PASSWORD;
    @Value("${limesurvey.survey.egresados.id}")
    private String EGRESADOS_SURVEY_ID;
    @Value("${limesurvey.survey.empleadores.id}")
    private String EMPLEADORES_SURVEY_ID;
    @Value("${limesurvey.auto-import.enabled:true}")
    private boolean autoImportEnabled;

    @Autowired
    private EgresadosSurveyRepository egresadosRepository;
    @Autowired
    private EmpleadoresSurveyRepository empleadoresRepository;

    public String getSessionKey() throws IOException {
        JSONObject request = new JSONObject();
        request.put("jsonrpc", "2.0");
        request.put("method", "get_session_key");

        JSONArray params = new JSONArray();
        params.put(USERNAME);
        params.put(PASSWORD);
        request.put("params", params);
        request.put("id", 1);

        log.debug("Request JSON: {}", request.toString());

        HttpURLConnection connection = (HttpURLConnection) new URL(API_URL).openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("Accept", "application/json");
        connection.setRequestProperty("User-Agent", "Java Client");
        connection.setDoOutput(true);
        connection.setConnectTimeout(30000);
        connection.setReadTimeout(30000);

        try (OutputStream os = connection.getOutputStream()) {
            byte[] input = request.toString().getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }

        int responseCode = connection.getResponseCode();
        log.debug("Response Code: {}", responseCode);

        if (responseCode != HttpURLConnection.HTTP_OK) {
            String errorResponse = readErrorResponse(connection);
            log.error("HTTP error code: {} - {} - Response: {}", responseCode, connection.getResponseMessage(), errorResponse);
            throw new IOException("HTTP error code: " + responseCode + " - " + connection.getResponseMessage());
        }

        try (BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder response = new StringBuilder();
            String responseLine;
            while ((responseLine = br.readLine()) != null) {
                response.append(responseLine.trim());
            }

            String responseStr = response.toString();
            log.debug("Raw response: {}", responseStr);

            JSONObject jsonResponse = new JSONObject(responseStr);
            if (jsonResponse.has("result")) {
                return jsonResponse.getString("result");
            } else if (jsonResponse.has("error") && !jsonResponse.isNull("error")) {
                JSONObject error = jsonResponse.getJSONObject("error");
                throw new RuntimeException("Error en la API: " + error.toString());
            } else {
                throw new RuntimeException("Respuesta inesperada de la API: " + responseStr);
            }
        } finally {
            connection.disconnect();
        }
    }

    private String readErrorResponse(HttpURLConnection connection) {
        try {
            if (connection.getErrorStream() != null) {
                BufferedReader br = new BufferedReader(new InputStreamReader(connection.getErrorStream(), StandardCharsets.UTF_8));
                StringBuilder response = new StringBuilder();
                String responseLine;
                while ((responseLine = br.readLine()) != null) {
                    response.append(responseLine.trim());
                }
                return response.toString();
            }
        } catch (Exception e) {
            log.warn("No se pudo leer la respuesta de error", e);
        }
        return "No se pudo obtener respuesta de error";
    }

    public void importAllSurveys() {
        if (!autoImportEnabled) {
            log.info("Auto import is disabled");
            return;
        }

        String sessionKey = null;
        try {
            sessionKey = getSessionKey();
            log.info("Successfully obtained session key: {}", sessionKey);

            importSurveyResponses(sessionKey, EGRESADOS_SURVEY_ID, "egresados");
            importSurveyResponses(sessionKey, EMPLEADORES_SURVEY_ID, "empleadores");

            log.info("Successfully imported all surveys");
        } catch (Exception e) {
            log.error("Error importing survey responses", e);
            throw new RuntimeException("Failed to import surveys: " + e.getMessage(), e);
        } finally {
            if (sessionKey != null) {
                try {
                    releaseSessionKey(sessionKey);
                    log.info("Session key released");
                } catch (Exception e) {
                    log.warn("Failed to release session key", e);
                }
            }
        }
    }

    private void importSurveyResponses(String sessionKey, String surveyId, String surveyType) {
        try {
            log.info("Starting import for {} survey {} using mass export approach", surveyType, surveyId);

            String allResponsesData = getResponseDataMassExport(sessionKey, surveyId);
            JSONObject jsonResponse = new JSONObject(allResponsesData);

            int importedCount = 0;
            int errorCount = 0;

            if (jsonResponse.has("responses")) {
                JSONArray responses = jsonResponse.getJSONArray("responses");
                log.info("Found {} responses in mass export for {} survey {}", responses.length(), surveyType, surveyId);

                for (int i = 0; i < responses.length(); i++) {
                    JSONObject responseObj = responses.getJSONObject(i);

                    for (String responseKey : responseObj.keySet()) {
                        try {
                            JSONObject responseData = responseObj.getJSONObject(responseKey);
                            String responseId = responseData.getString("id");

                            if (!isResponseImported(surveyId, responseId, surveyType)) {
                                saveResponse(surveyId, responseId, responseData.toString(), surveyType);
                                importedCount++;
                                log.info("✅ Successfully imported response {} for survey {}", responseId, surveyId);
                            } else {
                                log.debug("Response {} already imported for survey {}", responseId, surveyId);
                            }
                        } catch (Exception e) {
                            errorCount++;
                            log.error("❌ Failed to process response key {}: {}", responseKey, e.getMessage());
                        }
                    }
                }
            }

            log.info("Import completed for {} survey {}: {} successful, {} errors",
                    surveyType, surveyId, importedCount, errorCount);

        } catch (Exception e) {
            log.error("Error importing {} survey responses for survey {}", surveyType, surveyId, e);
        }
    }

    private String getResponseDataMassExport(String sessionKey, String surveyId) throws IOException {
        JSONObject request = new JSONObject();
        request.put("jsonrpc", "2.0");
        request.put("method", "export_responses");
        request.put("params", new JSONArray()
                .put(sessionKey)
                .put(surveyId)
                .put("json"));
        request.put("id", 1);

        JSONObject response = sendApiRequest(request);
        return processExportResponse(response, surveyId, "all");
    }

    private String processExportResponse(JSONObject response, String surveyId, String responseId) throws IOException {
        if (response.has("result") && !response.isNull("result")) {
            Object result = response.get("result");

            if (result instanceof String) {
                return decodeBase64LimeSurvey((String) result);
            } else if (result instanceof JSONObject) {
                JSONObject errorResult = (JSONObject) result;
                if (errorResult.has("status")) {
                    throw new IOException(errorResult.getString("status"));
                }
                throw new IOException("Unexpected JSON result: " + errorResult.toString());
            }
        }
        throw new IOException("No result in response");
    }

    private String decodeBase64LimeSurvey(String base64String) {
        try {
            byte[] decodedBytes = java.util.Base64.getDecoder().decode(base64String);
            String decodedString = new String(decodedBytes, StandardCharsets.UTF_8);
            log.debug("Base64 decoding successful, length: {}", decodedString.length());
            return decodedString;
        } catch (Exception e) {
            log.error("Failed to decode base64: {}", e.getMessage());
            return base64String;
        }
    }

    private boolean isResponseImported(String surveyId, String responseId, String surveyType) {
        return "egresados".equals(surveyType) ?
                egresadosRepository.existsBySurveyIdAndResponseId(surveyId, responseId) :
                empleadoresRepository.existsBySurveyIdAndResponseId(surveyId, responseId);
    }

    private void saveResponse(String surveyId, String responseId, String responseData, String surveyType) {
        if ("egresados".equals(surveyType)) {
            EgresadosSurvey response = new EgresadosSurvey(responseData, surveyId, responseId);
            egresadosRepository.save(response);
            log.info("Saved egresados response {} for survey {}", responseId, surveyId);
        } else {
            EmpleadoresSurvey response = new EmpleadoresSurvey(responseData, surveyId, responseId);
            empleadoresRepository.save(response);
            log.info("Saved empleadores response {} for survey {}", responseId, surveyId);
        }
    }

    private void releaseSessionKey(String sessionKey) throws IOException {
        JSONObject request = new JSONObject();
        request.put("jsonrpc", "2.0");
        request.put("method", "release_session_key");
        request.put("params", new JSONArray().put(sessionKey));
        request.put("id", 1);

        JSONObject response = sendApiRequest(request);

        if (response.has("result") && "OK".equals(response.getString("result"))) {
            log.debug("Session key released successfully");
        } else {
            log.warn("Session key release may have failed: {}", response.toString());
        }
    }

    private JSONObject sendApiRequest(JSONObject requestData) throws IOException {
        log.debug("Sending API request: {}", requestData.toString());

        HttpURLConnection connection = (HttpURLConnection) new URL(API_URL).openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("Accept", "application/json");
        connection.setRequestProperty("User-Agent", "Java Client");
        connection.setDoOutput(true);
        connection.setConnectTimeout(30000);
        connection.setReadTimeout(30000);

        try (OutputStream os = connection.getOutputStream()) {
            byte[] input = requestData.toString().getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }

        int responseCode = connection.getResponseCode();
        log.debug("API Response Code: {}", responseCode);

        if (responseCode != HttpURLConnection.HTTP_OK) {
            String errorResponse = readErrorResponse(connection);
            log.error("API HTTP error code: {} - {} - Response: {}", responseCode, connection.getResponseMessage(), errorResponse);
            throw new IOException("API HTTP error code: " + responseCode + " - " + connection.getResponseMessage());
        }

        try (BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder response = new StringBuilder();
            String responseLine;
            while ((responseLine = br.readLine()) != null) {
                response.append(responseLine.trim());
            }

            String responseStr = response.toString();
            log.debug("API Response: {}", responseStr);

            JSONObject jsonResponse = new JSONObject(responseStr);

            if (jsonResponse.has("error") && !jsonResponse.isNull("error")) {
                JSONObject error = jsonResponse.getJSONObject("error");
                String errorMessage = error.has("message") ? error.getString("message") : error.toString();
                throw new RuntimeException("LimeSurvey API Error: " + errorMessage);
            }

            if (jsonResponse.has("result") && jsonResponse.get("result") instanceof JSONObject) {
                JSONObject resultObj = jsonResponse.getJSONObject("result");
                if (resultObj.has("status") && resultObj.getString("status").contains("error")) {
                    log.warn("API returned error in result field: {}", resultObj.toString());
                }
            }

            return jsonResponse;
        } finally {
            connection.disconnect();
        }
    }
}