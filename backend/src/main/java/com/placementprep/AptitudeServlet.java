package com.placementprep;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.google.gson.Gson;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/aptitude-questions")
public class AptitudeServlet extends HttpServlet {

    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        String company = request.getParameter("company");
        String topic = request.getParameter("topic");
        String difficulty = request.getParameter("difficulty");

        if (company == null || company.isBlank()) {
            company = "All";
        }

        if (topic == null || topic.isBlank()) {
            topic = "All";
        }

        if (difficulty == null || difficulty.isBlank()) {
            difficulty = "All";
        }

        String sql = "SELECT id, company, topic, difficulty, "
                + "question_text, option_a, option_b, option_c, option_d, "
                + "correct_option, explanation "
                + "FROM aptitude_questions "
                + "WHERE (? = 'All' OR company = ?) "
                + "AND (? = 'All' OR topic = ?) "
                + "AND (? = 'All' OR difficulty = ?) "
                + "ORDER BY id";

        List<AptitudeQuestion> questions = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, company);
            statement.setString(2, company);

            statement.setString(3, topic);
            statement.setString(4, topic);

            statement.setString(5, difficulty);
            statement.setString(6, difficulty);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    AptitudeQuestion question = new AptitudeQuestion();

                    question.id = result.getInt("id");
                    question.company = result.getString("company");
                    question.topic = result.getString("topic");
                    question.difficulty = result.getString("difficulty");

                    question.question =
                            result.getString("question_text");

                    question.options = new String[]{
                        result.getString("option_a"),
                        result.getString("option_b"),
                        result.getString("option_c"),
                        result.getString("option_d")
                    };

                    String correctOption =
                            result.getString("correct_option");

                    question.answer = "ABCD".indexOf(
                            correctOption.toUpperCase()
                    );

                    question.explanation =
                            result.getString("explanation");

                    questions.add(question);
                }
            }

            response.getWriter().write(gson.toJson(questions));

        } catch (SQLException e) {

            getServletContext().log(
                    "Aptitude questions database error", e);

            response.setStatus(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR);

            response.getWriter().write(
                    "{\"error\":\"Unable to load aptitude questions.\"}");
        }
    }

    private static class AptitudeQuestion {

        int id;
        String company;
        String topic;
        String difficulty;
        String question;
        String[] options;
        int answer;
        String explanation;
    }
}
