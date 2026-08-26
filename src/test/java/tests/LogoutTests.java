package tests;

import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import models.login.LoginBodyModel;
import models.logout.LogoutBodyModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static specs.logout.LogoutSpec.logoutResponse400Spec;
import static specs.logout.LogoutSpec.logoutResponse401Spec;
import static tests.TestData.*;

@Feature("Авторизация")
@Story("POST /api/v1/auth/logout/")
public class LogoutTests extends TestBase {

    @Test
    @DisplayName("Позитивный: Успешный разлогин с валидным refresh-токеном")
    public void successfulLogoutTest() {
        String refreshToken = step("Получить валидный refresh-токен через авторизацию", () -> {
            LoginBodyModel loginData = new LoginBodyModel(LOGIN_USERNAME, LOGIN_PASSWORD);
            return api.auth.loginAndGetRefreshToken(loginData);
        });

        step("Отправить POST запрос на разлогин с полученным refresh-токеном", () -> {
            LogoutBodyModel logoutBody = new LogoutBodyModel(refreshToken);
            api.auth.logout(logoutBody);
        });
    }

    @Test
    @DisplayName("Негативный: Разлогин с недействительным refresh-токеном (401 Unauthorized)")
    public void logoutWithInvalidTokenTest() {
        LogoutBodyModel logoutBody = step("Подготовить тело запроса с недействительным refresh-токеном", () ->
                new LogoutBodyModel(INVALID_REFRESH_TOKEN)
        );

        var response = step("Отправить POST запрос на разлогин с невалидным токеном", () ->
                api.auth.logoutWithSpec(logoutBody, logoutResponse401Spec)
        );

        step("Проверить код и сообщение об ошибке (401 Unauthorized)", () -> {
            assertThat(response.path("detail").toString()).isEqualTo("Token is invalid");
            assertThat(response.path("code").toString()).isEqualTo("token_not_valid");
        });
    }

    @Test
    @DisplayName("Негативный: Разлогин с пустым refresh-токеном (400 Bad Request)")
    public void logoutWithEmptyTokenTest() {
        LogoutBodyModel logoutBody = step("Подготовить тело запроса с пустым refresh-токеном", () ->
                new LogoutBodyModel(EMPTY_STRING)
        );

        var response = step("Отправить POST запрос на разлогин с пустым токеном", () ->
                api.auth.logoutWithSpec(logoutBody, logoutResponse400Spec)
        );

        step("Проверить валидационную ошибку для поля refresh (400 Bad Request)", () ->
                assertThat(response.path("refresh[0]").toString()).isEqualTo(FIELD_REQUIRED_ERROR)
        );
    }
}