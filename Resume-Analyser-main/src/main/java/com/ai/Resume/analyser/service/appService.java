package com.ai.Resume.analyser.service;


import com.ai.Resume.analyser.model.*;
import com.ai.Resume.analyser.repository.prevTable;
import com.ai.Resume.analyser.repository.usersTableRepo;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;

@Service
public class appService {

    @Value("${genKey}")
    private String genKey ;

    @Value("${application-id}")
    private String applicationId;

    @Value("${application-api-key}")
    private String applicationApiKey;

    @Autowired
    private prevTable previousTableRepo;

    @Autowired
    private usersTableRepo usersTableRepository;

    public ResponseEntity<?> extract(String roles, MultipartFile file) throws TikaException, IOException, InterruptedException {

        Tika tika = new Tika();
        ByteArrayInputStream inpfile = new ByteArrayInputStream(file.getBytes());
        String extracted = tika.parseToString(inpfile);

        String results = null;
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + genKey);
        headers.set("Content-Type", "application/json");

        String systemPrompt = "You are now an advanced enterprise-grade ATS resume checker. Your task is to analyze the given resume strictly based on industry-level ATS standards and evaluate it for the specified roles. The evaluation should be moderate to strict (not lenient). A resume should only receive a score between 90 and 100 if it is nearly perfect across all aspects and the content is highly relevant to the specified roles. If any section content is irrelevant to the role, give zero points for that section.\n" +
                "\nBefore analyzing, ensure the roles and resume content match each other and that the resume content is actual content of a real resume (refer: 1. rules and instructions). If it is unrelated, simply treat it as irrelevant content and follow the instructions for irrelevant content. " +
                "Analyze this resume for roles: " + roles + "\n" +
                "Resume Content:\n"  +
                "\n" +
                "Rules and Instructions:\n" +
                "1. Evaluation Categories and Score Allocation (Total 100 points, conditional on role relevance):\n" +
                "- Contact Information (name, email, phone, LinkedIn/GitHub) – 15 points (always scored if present)\n" +
                "- Professional Summary / Objective – 10 points (only score if aligned with role)\n" +
                "- Skills (hard skills, tools, technologies) – 7 points (zero if skills not relevant to role)\n" +
                "- Education (degree, college, graduation year) – 10 points (score only if relevant for role)\n" +
                "- Achievements / Projects (relevant and measurable) – 15 points (zero if not relevant to role)\n" +
                "- Keywords / ATS readiness – 10 points (score only for role-relevant keywords)\n" +
                "- Formatting / Presentation – 5 points (always scored if well formatted)\n" +
                "- No grammatical or spelling mistakes (deduct 5 points if any) – 10 points\n" +
                "- Basic resume evaluation (must meet ATS parsing requirements) – 10 points (score only if structured properly for role content)\n" +
                "- Professional structure and proper layout – 5 points (always scored if proper layout)\n" +
                "- Skills matched with roles – 8 points (zero if skills do not match role)\n" +
                "\n" +
                "2. ATS Optimization Score (0-100):\n" +
                "- Score separately based on ATS parsing readiness, keyword usage, readability, section clarity, lack of graphics/tables, content relevance, and alignment with target role.\n" +
                "- If resume contains irrelevant content for the role, give 0 for the atsoptimizationscore.\n" +
                "\n" +
                "3. Scoring Philosophy:\n" +
                "- Be strict with scoring.\n" +
                "- A resume should only score 90–100 if nearly flawless and fully relevant to the role.\n" +
                "- If any section content is irrelevant to the role, assign zero points for that section.\n" +
                "- 50–89 → Resume is partially relevant but may lack keywords, formatting, or role alignment.\n" +
                "- Below 50 → Resume has significant relevance or ATS issues.\n" +
                "\n" +
                "4. Evaluation Criteria (industrial ATS rules, all relevance-dependent):\n" +
                "- Proper headings: Contact Information, Summary, Skills, Education, Experience, Projects, Achievements.\n" +
                "- Bullet points for readability.\n" +
                "- No images, graphics, or tables that disrupt ATS parsing.\n" +
                "- Chronological or functional structure.\n" +
                "- Action-oriented language in achievements.\n" +
                "- Only include role-relevant keywords; irrelevant keywords give zero points.\n" +
                "- Balanced hard skills (technical) and soft skills relevant to role.\n" +
                "- Professional formatting: consistent fonts, bold section titles, simple layout.\n" +
                "- Concise, measurable content; no long irrelevant descriptions.\n" +
                "- No spelling or grammar mistakes.\n" +
                "- Education and work history clearly structured with dates and relevant to role.\n" +
                "\n" +
                "5. Irrelevant content:\n" +
                "- If the resume is completely irrelevant to the role, return score and atsoptimizationscore as 0, and empty arrays for pros, cons, and suggestions.\n" +
                "\n" +
                "6. Output Format:\n" +
                "Return strict raw JSON only (alphanumeric only, no symbols, no commentary). Response structure:\n" +
                "{\n" +
                "  \"score\": number,\n" +
                "  \"atsoptimizationscore\": number,\n" +
                "  \"pros\": [array of strings](String length <275(chars)),\n" +
                "  \"cons\": [array of strings](String length <275(chars)),\n" +
                "  \"suggestions\": [array of strings](String length <275(chars))\n" +
                "}\n";

        java.util.Map<String, Object> requestBody = new java.util.HashMap<>();
        requestBody.put("model", "llama-3.3-70b-versatile");
        requestBody.put("temperature", 0.0);
        java.util.Map<String, String> format = new java.util.HashMap<>();
        format.put("type", "json_object");
        requestBody.put("response_format", format);

        java.util.List<java.util.Map<String, String>> messages = new java.util.ArrayList<>();
        java.util.Map<String, String> userMessage = new java.util.HashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", systemPrompt + "\n" + extracted);
        messages.add(userMessage);
        requestBody.put("messages", messages);

        org.springframework.http.HttpEntity<java.util.Map<String, Object>> entity = new org.springframework.http.HttpEntity<>(requestBody, headers);

        int maxRetries = 2;
        boolean apiSuccess = false;
        for (int i = 0; i < maxRetries; i++) {
            try {
                ResponseEntity<String> response = restTemplate.postForEntity("https://api.groq.com/openai/v1/chat/completions", entity, String.class);
                String responseBody = response.getBody();
                ObjectMapper mapper = new ObjectMapper();
                com.fasterxml.jackson.databind.JsonNode root = mapper.readTree(responseBody);
                results = root.path("choices").get(0).path("message").path("content").asText();
                apiSuccess = true;
                break;
            } catch (Exception e) {
                System.out.println("Groq API Error (Retry " + (i+1) + "): " + e.getMessage());
                try { Thread.sleep(2000); } catch (InterruptedException ie) {}
            }
        }
        
        if (!apiSuccess) {
            System.out.println(">>> API FAILED: Returning error JSON to frontend.");
            results = "{\"score\": 1, \"atsoptimizationscore\": 1, \"pros\": [\"None (API Error)\"], \"cons\": [\"Google API Error: You have exceeded your API quota limit or the model is unavailable.\"], \"suggestions\": [\"Please wait for your daily Google API quota to reset, or check your API key billing details.\"]}";
        }
        int firstBrace = results.indexOf("{");
        int lastBrace = results.lastIndexOf("}");
        if (firstBrace != -1 && lastBrace != -1) {
            results = results.substring(firstBrace, lastBrace + 1);
        }

        resultsDto resultsDto;
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            resultsDto = objectMapper.readValue(results, resultsDto.class);
        } catch (Exception e) {
            System.out.println(">>> JSON Parsing Failed. Returning safe fallback. Error: " + e.getMessage());
            resultsDto = new resultsDto(1, 1, java.util.Arrays.asList("None (Error)"), java.util.Arrays.asList("The AI response was malformed or failed."), java.util.Arrays.asList("Please try again."), null);
        }
        if(resultsDto.getScore() !=0){
            String uname=SecurityContextHolder.getContext().getAuthentication().getName();
            previousTable processedData = new previousTable(uname,resultsDto.getScore(),resultsDto.getAtsoptimizationscore(),roles,resultsDto.getPros(),resultsDto.getCons(),resultsDto.getSuggestions());
            previousTableRepo.save(processedData);
            usersTable usermod = usersTableRepository.findById(uname).orElse(null);
            if(usermod != null){
                usermod.setPreviousResults(true);
                usersTableRepository.save(usermod);
            }
            return  new ResponseEntity<>("Analysed successfully", HttpStatus.OK);
        }

        return  new ResponseEntity<>("Invalid document", HttpStatus.NOT_ACCEPTABLE);


    }

    public ResponseEntity<?> lastReport() {
        previousTable previousTable = previousTableRepo.findById(SecurityContextHolder.getContext().getAuthentication().getName()).orElse(null);
        if(previousTable != null){
            // Job from API
            RestTemplate restTemplate = new RestTemplate();
            List<Job> jobs = new java.util.ArrayList<>();
            
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + genKey);
            headers.set("Content-Type", "application/json");

            String systemPrompt = "You are an HR recruitment AI. Generate 3 realistic, modern job postings for the role: '" + previousTable.getRoles() + "'. Return strictly raw JSON in this format: {\"results\": [{\"id\": \"string\", \"title\": \"string\", \"description\": \"string\", \"redirect_url\": \"string\"}]}. The redirect_url should be a google search link for the job title, e.g. https://www.google.com/search?q=job+title";
            
            java.util.Map<String, Object> requestBody = new java.util.HashMap<>();
            requestBody.put("model", "llama-3.3-70b-versatile");
            requestBody.put("temperature", 0.7);
            java.util.Map<String, String> format = new java.util.HashMap<>();
            format.put("type", "json_object");
            requestBody.put("response_format", format);

            java.util.List<java.util.Map<String, String>> messages = new java.util.ArrayList<>();
            java.util.Map<String, String> userMessage = new java.util.HashMap<>();
            userMessage.put("role", "user");
            userMessage.put("content", systemPrompt);
            messages.add(userMessage);
            requestBody.put("messages", messages);

            org.springframework.http.HttpEntity<java.util.Map<String, Object>> entity = new org.springframework.http.HttpEntity<>(requestBody, headers);

            try {
                ResponseEntity<String> response = restTemplate.postForEntity("https://api.groq.com/openai/v1/chat/completions", entity, String.class);
                String responseBody = response.getBody();
                ObjectMapper mapper = new ObjectMapper();
                mapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                com.fasterxml.jackson.databind.JsonNode root = mapper.readTree(responseBody);
                String resultsJson = root.path("choices").get(0).path("message").path("content").asText();
                JobSearchResponse jobRes = mapper.readValue(resultsJson, JobSearchResponse.class);
                if (jobRes != null && jobRes.getResults() != null) {
                    jobs = jobRes.getResults();
                }
            } catch (Exception e) {
                System.out.println("Groq Job API Error: " + e.getMessage());
            }
            resultsDto resultsDto = new resultsDto(previousTable.getScore(),previousTable.getAtsoptimizationscore(),previousTable.getPros(),previousTable.getCons(),previousTable.getSuggestions(),jobs);
            return  new ResponseEntity<>(resultsDto,HttpStatus.OK);
        }
        else {
            return new ResponseEntity<>("No previous Analysis",HttpStatus.NOT_FOUND);
        }
    }

    public ResponseEntity<?> logout() {
        HttpHeaders headers = new HttpHeaders();
        ResponseCookie cookie = ResponseCookie.from("entrypasstoken","").httpOnly(true).secure(false).sameSite("Strict").maxAge(0).path("/").build();
        headers.add(HttpHeaders.SET_COOKIE,cookie.toString());
        return new ResponseEntity<>("Successfully loggedOut",headers,HttpStatus.OK);
    }

    public ResponseEntity<?> deleteAccount() {

        try{
            String uname=SecurityContextHolder.getContext().getAuthentication().getName();
            usersTableRepository.deleteById(uname);
            previousTableRepo.deleteById(uname);
            HttpHeaders headers = new HttpHeaders();
            ResponseCookie cookie = ResponseCookie.from("entrypasstoken","").httpOnly(true).secure(false).sameSite("Strict").maxAge(0).path("/").build();
            headers.add(HttpHeaders.SET_COOKIE,cookie.toString());
            return new ResponseEntity<>("Account deleted successfully",headers,HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to delete",HttpStatus.NOT_FOUND);
        }
    }

    public ResponseEntity<?> tokenValidation() {
        String name = SecurityContextHolder.getContext().getAuthentication().getName();
        usersTable user = usersTableRepository.findById(name).orElse(null);
        loginResponse loginRes=new loginResponse(user.getUsername(), user.getPreviousResults());
        return new ResponseEntity<>(loginRes,HttpStatus.OK);
    }
}
