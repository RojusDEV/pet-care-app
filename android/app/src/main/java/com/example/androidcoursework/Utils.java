package com.example.androidcoursework;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;

public class Utils {
    public static final String HOME_URL = "http://192.168.56.1:8080/";
    public static final String VALIDATE_USER_URL = HOME_URL + "users/validateUser";

    public static final String GET_CLIENT = HOME_URL + "users/clientById/";
    public static final String GET_EMPLOYEE = HOME_URL + "users/employeeById/";
    public static final String GET_COMPANIES = HOME_URL + "users/allCompanies";
    public static final String CREATE_USER_URL = HOME_URL + "users/createUser";
    public static final String SEARCH_SERVICES_URL = HOME_URL + "services/search";

    public static String sendRequest(String requestUrl, String requestBody, String requestMethod) throws IOException {
        URL url = new URL(requestUrl);
        HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
        httpURLConnection.setRequestMethod(requestMethod);
        httpURLConnection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        httpURLConnection.setReadTimeout(15000);
        httpURLConnection.setConnectTimeout(15000);
        httpURLConnection.setRequestProperty("Accept", "application/json");
        httpURLConnection.setDoInput(true);

        // setDoOutput(true) ant Android'o paverčia GET užklausą į POST,
        // todėl jį įjungiam tik tada, kai tikrai siunčiam body.
        if (requestBody != null) {
            httpURLConnection.setDoOutput(true);
            OutputStream outputStream = httpURLConnection.getOutputStream();
            BufferedWriter bufferedWriter = new BufferedWriter(new OutputStreamWriter(outputStream, "UTF-8"));
            bufferedWriter.write(requestBody);
            bufferedWriter.close();
            outputStream.close();
        }

        int code = httpURLConnection.getResponseCode();
        System.out.println("Response code: " + code);

        if (code >= 200 && code < 300) { // 200 OK, 201 Created ir t.t.
            BufferedReader in = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream()));
            String line;
            StringBuffer response = new StringBuffer();
            while ((line = in.readLine()) != null) {
                response.append(line);
            }
            in.close();
            return response.toString();
        } else {
            return "Error";
        }
    }
}
