package tests;

import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import models.registration.ExistingUserResponseModel;
import models.registration.RegistrationBodyModel;
import models.registration.SuccessfulRegistrationResponseModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static specs.registration.RegistrationSpec.registrationResponse400Spec;
import static tests.TestData.*;

@Feature("Регистрация")
@Story("POST /api/v1/users/register/")
public class RegistrationTests extends TestBase {

    String username;
    String password;

    @BeforeEach
    public void prepareTestData() {
        step("Сгенерировать уникальные логин и пароль для теста", () -> {
            username = "user_" + System.currentTimeMillis();
            password = "pass_" + System.currentTimeMillis();
        });
    }

    @Test
    @DisplayName("Позитивный: Успешная регистрация нового пользователя")
    public void successfulRegistrationTest() {
        RegistrationBodyModel registrationData = step("Подготовить данные для нового пользователя", () ->
                new RegistrationBodyModel(username, password)
        );

        SuccessfulRegistrationResponseModel registrationResponse = step("Отправить POST запрос на регистрацию", () ->
                api.users.register(registrationData)
        );

        step("Проверить корректность структуры и значений ответа успешной регистрации", () -> {
            assertThat(registrationResponse.id()).isGreaterThan(0);
            assertThat(registrationResponse.username()).isEqualTo(username);
            assertThat(registrationResponse.firstName()).isEqualTo("");
            assertThat(registrationResponse.lastName()).isEqualTo("");
            assertThat(registrationResponse.email()).isEqualTo("");
            assertThat(registrationResponse.remoteAddr()).matches(REGISTRATION_IP_REGEXP);
        });
    }

    @Test
    @DisplayName("Негативный: Повторная регистрация существующего пользователя")
    public void existingUserWrongRegistrationTest() {
        RegistrationBodyModel registrationData = step("Подготовить тестовые данные пользователя", () ->
                new RegistrationBodyModel(username, password)
        );

        step("Зарегистрировать пользователя в первый раз", () -> {
            SuccessfulRegistrationResponseModel firstRegistrationResponse = api.users.register(registrationData);
            assertThat(firstRegistrationResponse.username()).isEqualTo(username);
        });

        ExistingUserResponseModel secondRegistrationResponse = step("Попытаться повторно зарегистрировать того же пользователя", () ->
                api.users.registerExistingUser(registrationData)
        );

        step("Проверить сообщение об ошибке существования пользователя", () -> {
            String expectedError = REGISTRATION_EXISTING_USER_ERROR;
            String actualError = secondRegistrationResponse.username().get(0);
            assertThat(actualError).isEqualTo(expectedError);
        });
    }

    @Test
    @DisplayName("Негативный: Регистрация без пароля (400 Bad Request)")
    public void registrationWithoutPasswordTest() {
        RegistrationBodyModel registrationData = step("Подготовить данные без пароля", () ->
                new RegistrationBodyModel(username, EMPTY_STRING)
        );

        var response = step("Отправить POST запрос на регистрацию с пустым паролем", () ->
                api.users.registerWithSpec(registrationData, registrationResponse400Spec)
        );

        step("Проверить наличие ошибки обязательности поля password (400 Bad Request)", () ->
                assertThat(response.path("password[0]").toString()).isEqualTo(FIELD_REQUIRED_ERROR)
        );
    }

    @Test
    @DisplayName("Негативный: Регистрация без логина (400 Bad Request)")
    public void registrationWithoutUsernameTest() {
        RegistrationBodyModel registrationData = step("Подготовить данные без логина", () ->
                new RegistrationBodyModel(EMPTY_STRING, password)
        );

        var response = step("Отправить POST запрос на регистрацию с пустым логином", () ->
                api.users.registerWithSpec(registrationData, registrationResponse400Spec)
        );

        step("Проверить наличие ошибки обязательности поля username (400 Bad Request)", () ->
                assertThat(response.path("username[0]").toString()).isEqualTo(FIELD_REQUIRED_ERROR)
        );
    }
}