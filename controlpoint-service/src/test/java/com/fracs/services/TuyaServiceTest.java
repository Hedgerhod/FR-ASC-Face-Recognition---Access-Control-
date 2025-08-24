package com.fracs.services;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fracs.models.enums.TuyaCommandCode;

@ExtendWith(MockitoExtension.class)
class TuyaServiceTest {

  @InjectMocks
  private TuyaService tuyaService;

  private String testClientId;
  private String testSecret;
  private String testBaseUrl;
  private String testDeviceId;
  private String testToken;

  @BeforeEach
  void setUp() {
    setupTestData();
  }

  private void setupTestData() {
    testClientId = "test-client-id";
    testSecret = "test-secret-key";
    testBaseUrl = "https://openapi.tuyacn.com";
    testDeviceId = "device123";
    testToken = "access-token-123";
  }

  @Test
  void testHmacSha256_success() throws Exception {
    // Given
    String secret = "secret-key";
    String data = "test-data";

    // When
    String result = tuyaService.hmacSha256(secret, data);

    // Then
    assertNotNull(result);
    assertEquals(64, result.length()); // SHA256 produces 32 bytes = 64 hex chars
    assertTrue(result.matches("[0-9A-F]+"));
  }

  @Test
  void testHmacSha256_emptyData() throws Exception {
    // Given
    String secret = "secret-key";
    String data = "";

    // When
    String result = tuyaService.hmacSha256(secret, data);

    // Then
    assertNotNull(result);
    assertEquals(64, result.length());
    assertTrue(result.matches("[0-9A-F]+"));
  }

  @Test
  void testHmacSha256_emptySecret() throws Exception {
    // Given
    String secret = "";
    String data = "test-data";

    // When & Then - Empty secret should throw IllegalArgumentException
    assertThrows(IllegalArgumentException.class, () -> {
      tuyaService.hmacSha256(secret, data);
    });
  }

  @Test
  void testSha256Hex_success() throws Exception {
    // Given
    String data = "test-data";

    // When
    String result = tuyaService.sha256Hex(data);

    // Then
    assertNotNull(result);
    assertEquals(64, result.length()); // SHA256 produces 32 bytes = 64 hex chars
    assertTrue(result.matches("[0-9a-f]+"));
  }

  @Test
  void testSha256Hex_emptyString() throws Exception {
    // Given
    String data = "";

    // When
    String result = tuyaService.sha256Hex(data);

    // Then
    assertNotNull(result);
    assertEquals(64, result.length());
    assertTrue(result.matches("[0-9a-f]+"));
  }

  @Test
  void testSha256Hex_specialCharacters() throws Exception {
    // Given
    String data = "special!@#$%^&*()_+-=[]{}|;':\",./<>?";

    // When
    String result = tuyaService.sha256Hex(data);

    // Then
    assertNotNull(result);
    assertEquals(64, result.length());
    assertTrue(result.matches("[0-9a-f]+"));
  }

  @Test
  void testSha256Hex_unicodeCharacters() throws Exception {
    // Given
    String data = "测试数据 Test データ";

    // When
    String result = tuyaService.sha256Hex(data);

    // Then
    assertNotNull(result);
    assertEquals(64, result.length());
    assertTrue(result.matches("[0-9a-f]+"));
  }

  @Test
  void testBuildSignV2_withBody() throws Exception {
    // Given
    String method = "POST";
    String path = "/v1.0/token";
    String query = "grant_type=1";
    Map<String, Object> body = new HashMap<>();
    body.put("key", "value");
    body.put("number", 123);
    String t = "1234567890";
    String clientId = "test-client";
    String secret = "test-secret";
    String token = "test-token";

    // When
    String result = tuyaService.buildSignV2(method, path, query, body, t, clientId, secret, token);

    // Then
    assertNotNull(result);
    assertEquals(64, result.length());
    assertTrue(result.matches("[0-9A-F]+"));
  }

  @Test
  void testBuildSignV2_withNullBody() throws Exception {
    // Given
    String method = "GET";
    String path = "/v1.0/devices";
    String query = null;
    Object body = null;
    String t = "1234567890";
    String clientId = "test-client";
    String secret = "test-secret";
    String token = null;

    // When
    String result = tuyaService.buildSignV2(method, path, query, body, t, clientId, secret, token);

    // Then
    assertNotNull(result);
    assertEquals(64, result.length());
    assertTrue(result.matches("[0-9A-F]+"));
  }

  @Test
  void testBuildSignV2_withEmptyQuery() throws Exception {
    // Given
    String method = "GET";
    String path = "/v1.0/devices";
    String query = "";
    Object body = null;
    String t = "1234567890";
    String clientId = "test-client";
    String secret = "test-secret";
    String token = "test-token";

    // When
    String result = tuyaService.buildSignV2(method, path, query, body, t, clientId, secret, token);

    // Then
    assertNotNull(result);
    assertEquals(64, result.length());
    assertTrue(result.matches("[0-9A-F]+"));
  }

  @Test
  void testBuildSignV2_caseInsensitiveMethod() throws Exception {
    // Given
    String lowerMethod = "post";
    String upperMethod = "POST";
    String path = "/v1.0/test";
    String query = "";
    Object body = null;
    String t = "1234567890";

    // When
    String lowerResult = tuyaService.buildSignV2(lowerMethod, path, query, body, t, testClientId, testSecret,
        testToken);
    String upperResult = tuyaService.buildSignV2(upperMethod, path, query, body, t, testClientId, testSecret,
        testToken);

    // Then
    assertEquals(upperResult, lowerResult); // Should be same since method is converted to uppercase
  }

  @Test
  void testBuildSignV2_withComplexBody() throws Exception {
    // Given
    String method = "POST";
    String path = "/v1.0/devices/commands";
    String query = "";
    Map<String, Object> body = new HashMap<>();
    Map<String, Object> command = new HashMap<>();
    command.put("code", "switch_led");
    command.put("value", true);
    body.put("commands", new Object[] { command });

    String t = "1234567890";

    // When
    String result = tuyaService.buildSignV2(method, path, query, body, t, testClientId, testSecret, testToken);

    // Then
    assertNotNull(result);
    assertEquals(64, result.length());
    assertTrue(result.matches("[0-9A-F]+"));
  }

  @Test
  void testBuildSignV2_withLongPath() throws Exception {
    // Given
    String method = "GET";
    String path = "/v2.0/cloud/thing/very/long/path/with/multiple/segments/device123";
    String query = "filter=active&limit=100&offset=0";
    String t = "1234567890";

    // When
    String result = tuyaService.buildSignV2(method, path, query, null, t, testClientId, testSecret, testToken);

    // Then
    assertNotNull(result);
    assertEquals(64, result.length());
    assertTrue(result.matches("[0-9A-F]+"));
  }

  @Test
  void testBuildSignV2_withSpecialCharactersInPath() throws Exception {
    // Given
    String method = "GET";
    String path = "/v1.0/devices/device-with-special-chars_123";
    String query = "name=device%20test&type=sensor";
    String t = "1234567890";

    // When
    String result = tuyaService.buildSignV2(method, path, query, null, t, testClientId, testSecret, testToken);

    // Then
    assertNotNull(result);
    assertEquals(64, result.length());
    assertTrue(result.matches("[0-9A-F]+"));
  }

  @Test
  void testBuildSignV2_consistentResults() throws Exception {
    // Given
    String method = "POST";
    String path = "/v1.0/test";
    String query = "param=value";
    Map<String, Object> body = new HashMap<>();
    body.put("test", "data");
    String t = "1234567890";

    // When - Call multiple times with same parameters
    String result1 = tuyaService.buildSignV2(method, path, query, body, t, testClientId, testSecret, testToken);
    String result2 = tuyaService.buildSignV2(method, path, query, body, t, testClientId, testSecret, testToken);
    String result3 = tuyaService.buildSignV2(method, path, query, body, t, testClientId, testSecret, testToken);

    // Then - Results should be identical
    assertEquals(result1, result2);
    assertEquals(result2, result3);
    assertEquals(result1, result3);
  }

  @Test
  void testHmacSha256_consistentResults() throws Exception {
    // Given
    String secret = "consistent-secret";
    String data = "consistent-data";

    // When - Call multiple times
    String result1 = tuyaService.hmacSha256(secret, data);
    String result2 = tuyaService.hmacSha256(secret, data);
    String result3 = tuyaService.hmacSha256(secret, data);

    // Then - Results should be identical
    assertEquals(result1, result2);
    assertEquals(result2, result3);
    assertEquals(result1, result3);
  }

  @Test
  void testSha256Hex_consistentResults() throws Exception {
    // Given
    String data = "consistent-test-data";

    // When - Call multiple times
    String result1 = tuyaService.sha256Hex(data);
    String result2 = tuyaService.sha256Hex(data);
    String result3 = tuyaService.sha256Hex(data);

    // Then - Results should be identical
    assertEquals(result1, result2);
    assertEquals(result2, result3);
    assertEquals(result1, result3);
  }

  @Test
  void testHmacSha256_differentInputs() throws Exception {
    // Given
    String secret = "test-secret";
    String data1 = "data1";
    String data2 = "data2";

    // When
    String result1 = tuyaService.hmacSha256(secret, data1);
    String result2 = tuyaService.hmacSha256(secret, data2);

    // Then - Results should be different
    assertNotEquals(result1, result2);
    assertEquals(64, result1.length());
    assertEquals(64, result2.length());
  }

  @Test
  void testSha256Hex_differentInputs() throws Exception {
    // Given
    String data1 = "test-data-1";
    String data2 = "test-data-2";

    // When
    String result1 = tuyaService.sha256Hex(data1);
    String result2 = tuyaService.sha256Hex(data2);

    // Then - Results should be different
    assertNotEquals(result1, result2);
    assertEquals(64, result1.length());
    assertEquals(64, result2.length());
  }

  @Test
  void testTuyaCommandCode_enum() {
    // Test that all enum values have required properties
    TuyaCommandCode[] commands = TuyaCommandCode.values();

    for (TuyaCommandCode command : commands) {
      // Then
      assertNotNull(command.getCode());
      assertNotNull(command.getDefaultCommandJson());
      assertFalse(command.getCode().isEmpty());
      assertFalse(command.getDefaultCommandJson().isEmpty());
      assertTrue(command.getDefaultCommandJson().contains("commands"));
      assertTrue(command.getDefaultCommandJson().contains(command.getCode()));
    }
  }

  @Test
  void testBuildSignV2_edgeCases() throws Exception {
    // Test with minimum valid inputs
    String result = tuyaService.buildSignV2("GET", "/", "", null, "0", "c", "s", "");
    assertNotNull(result);
    assertEquals(64, result.length());

    // Test with very long strings
    StringBuilder longString = new StringBuilder();
    for (int i = 0; i < 1000; i++) {
      longString.append("a");
    }
    String longResult = tuyaService.buildSignV2("POST", "/" + longString.toString(),
        "param=" + longString.toString(), null, "123", "client", "secret", "token");
    assertNotNull(longResult);
    assertEquals(64, longResult.length());
  }
}
