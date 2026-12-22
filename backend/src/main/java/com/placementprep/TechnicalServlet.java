package com.placementprep;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/technical-questions")
public class TechnicalServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String company = request.getParameter("company");
        String topic = request.getParameter("topic");
        String difficulty = request.getParameter("difficulty");

        StringBuilder sql = new StringBuilder(
            "SELECT id, company, topic, difficulty, question_text, " +
            "option_a, option_b, option_c, option_d, correct_option, explanation " +
            "FROM technical_questions WHERE 1=1"
        );

        List<String> filters = new ArrayList<>();

        if (company != null && !company.isBlank() && !company.equalsIgnoreCase("All")) {
            sql.append(" AND company = ?");
            filters.add(company);
        }

        if (topic != null && !topic.isBlank() && !topic.equalsIgnoreCase("All")) {
            sql.append(" AND topic = ?");
            filters.add(topic);
        }

        if (difficulty != null && !difficulty.isBlank()
                && !difficulty.equalsIgnoreCase("All")) {
            sql.append(" AND difficulty = ?");
            filters.add(difficulty);
        }

        sql.append(" ORDER BY id");

        List<Map<String, Object>> questions = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            for (int i = 0; i < filters.size(); i++) {
                ps.setString(i + 1, filters.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> question = new LinkedHashMap<>();

                    question.put("id", rs.getInt("id"));
                    question.put("company", rs.getString("company"));
                    question.put("topic", rs.getString("topic"));
                    question.put("difficulty", rs.getString("difficulty"));
                    question.put("question", rs.getString("question_text"));

                    List<String> options = new ArrayList<>();
                    options.add(rs.getString("option_a"));
                    options.add(rs.getString("option_b"));
                    options.add(rs.getString("option_c"));
                    options.add(rs.getString("option_d"));

                    question.put("options", options);
                    question.put("answer",
                        "ABCD".indexOf(rs.getString("correct_option").toUpperCase()));
                    question.put("explanation", rs.getString("explanation"));

                    questions.add(question);
                }
            }

            response.getWriter().write(gson.toJson(questions));

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            Map<String, String> error = new LinkedHashMap<>();
            error.put("error", "Unable to load technical questions.");
            response.getWriter().write(gson.toJson(error));
            e.printStackTrace();
        }
    }
}
