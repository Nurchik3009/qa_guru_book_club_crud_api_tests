package tests;

import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import models.login.LoginBodyModel;
import models.user.UpdateUserBodyModel;
import models.user.UserResponseModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static specs.user.UserSpec.*;
import static tests.TestData.*;

@Feature("Управление пользователями")
@Story("PUT/PATCH /api/v1/users/me/")
public class UpdateUserTests extends TestBase {

    private String accessToken;

    @BeforeEach
    public void auth() {
        accessToken = step("Получить access-токен для авторизации", () -> {
            LoginBodyModel loginData = new LoginBodyModel(LOGIN_USERNAME, LOGIN_PASSWORD);
            return api.auth.loginAndGetAccessToken(loginData);
        });
    }

    @Test
    @DisplayName("Позитивный: Успешное обновление имени, фамилии и email")
    public void successfulUpdateUserTest() {
        UpdateUserBodyModel updateData = step("Подготовить новые данные профиля", () ->
                new UpdateUserBodyModel(
                        UPDATED_FIRST_NAME,
                        UPDATED_LAST_NAME,
                        UPDATED_EMAIL
                )
        );

        UserResponseModel response = step("Отправить запрос на обновление профиля с валидным токеном", () ->
                api.users.updateUser(accessToken, updateData)
        );

        step("Проверить, что данные профиля успешно обновились", () -> {
            assertThat(response.firstName()).isEqualTo(UPDATED_FIRST_NAME);
            assertThat(response.lastName()).isEqualTo(UPDATED_LAST_NAME);
            assertThat(response.email()).isEqualTo(UPDATED_EMAIL);
        });
    }

    @Test
    @DisplayName("Негативный: Обновление с некорректным форматом email (400 Bad Request)")
    public void updateUserWithInvalidEmailTest() {
        UpdateUserBodyModel updateData = step("Подготовить данные профиля с невалидным email", () ->
                new UpdateUserBodyModel(
                        UPDATED_FIRST_NAME,
                        UPDATED_LAST_NAME,
                        INVALID_EMAIL
                )
        );

        var response = step("Отправить запрос на обновление профиля с некорректным email", () ->
                api.users.updateUserWithSpec(accessToken, updateData, userResponse400Spec)
        );

        step("Проверить наличие ошибки валидации email (400 Bad Request)", () ->
                assertThat(response.path("email[0]").toString()).isEqualTo(INVALID_EMAIL_ERROR)
        );
    }

    @Test
    @DisplayName("Негативный: Обновление пользователя без токена авторизации (401 Unauthorized)")
    public void updateUserWithoutTokenTest() {
        UpdateUserBodyModel updateData = step("Подготовить данные профиля для обновления", () ->
                new UpdateUserBodyModel(
                        UPDATED_FIRST_NAME,
                        UPDATED_LAST_NAME,
                        UPDATED_EMAIL
                )
        );

        var response = step("Отправить запрос на обновление профиля без авторизационного токена", () ->
                api.users.updateUserWithSpec(EMPTY_STRING, updateData, userResponse401Spec)
        );

        step("Проверить сообщение об ошибке авторизации (401 Unauthorized)", () ->
                assertThat(response.path("detail").toString()).isEqualTo(UNAUTHORIZED_ERROR)
        );
    }
}