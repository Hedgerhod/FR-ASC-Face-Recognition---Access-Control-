package com.fracs.user_service.services;

import vn.edu.fpt.model.requests.ForgotPasswordRequest;
import vn.edu.fpt.model.requests.GoogleCallbackRequest;
import vn.edu.fpt.model.requests.GoogleLoginRequest;
import vn.edu.fpt.model.requests.GoogleRegisterRequest;
import vn.edu.fpt.model.requests.LoginRequest;
import vn.edu.fpt.model.requests.RegisterCustomerRequest;
import vn.edu.fpt.model.requests.TokenRefreshRequest;
import vn.edu.fpt.model.responses.BaseResponse;

public interface IAuthenticationService {
    /**
     * Authenticates a user with username and password
     *
     * @param loginRequest contains username and password
     * @return BaseResponse with auth token and user info
     */
    BaseResponse login(LoginRequest loginRequest);

    /**
     * Registers a new user with the system
     * 
     * @param registerRequest contains user registration data
     * @return BaseResponse with success/failure message
     */
    BaseResponse register(RegisterCustomerRequest registerRequest);

    /**
     * Refreshes the user's access token
     *
     * @param request contains the refresh token
     * @return BaseResponse with new access token
     */
    BaseResponse refreshToken(TokenRefreshRequest request);

    /**
     * Logs out the current user
     *
     * @return BaseResponse with logout confirmation
     */
    BaseResponse logout();

    /**
     * Logs out the user with the provided authorization token
     *
     * @param authHeader The authorization header containing the token
     * @return BaseResponse with logout confirmation
     */
    BaseResponse logout(String authHeader);

    /**
     * Verifies a user's email with the provided token
     *
     * @param token verification token
     * @return BaseResponse with verification result
     */
    BaseResponse verifyEmail(String token);

    /**
     * Handles forgot password request
     *
     * @param forgotPasswordRequest contains email for password reset
     * @return BaseResponse with password reset information
     */
    BaseResponse forgotPassword(ForgotPasswordRequest forgotPasswordRequest);

    /**
     * Authenticates a user with Google OAuth token
     *
     * @param googleLoginRequest contains Google token and user info
     * @return BaseResponse with auth token and user info
     */
    BaseResponse loginWithGoogle(GoogleLoginRequest googleLoginRequest);

    /**
     * Registers a new user with Google OAuth
     * 
     * @param googleRegisterRequest contains Google token and user registration data
     * @return BaseResponse with success/failure message
     */
    BaseResponse registerWithGoogle(GoogleRegisterRequest googleRegisterRequest);

    /**
     * Handles Google OAuth callback with authorization code
     * 
     * @param callbackRequest contains authorization code from Google
     * @return BaseResponse with auth token and user info
     */
    BaseResponse handleGoogleCallback(GoogleCallbackRequest callbackRequest);

    /**
     * Generates Google OAuth authorization URL for login or register
     * 
     * @param redirectUri custom redirect URI (optional)
     * @param flow        "login" or "register" to specify the flow
     * @return BaseResponse with Google OAuth URL
     */
    BaseResponse getGoogleOAuthUrl(String redirectUri, String flow);

    /**
     * Handles Google OAuth callback for both login and register flows
     * 
     * @param code  authorization code from Google
     * @param state state parameter for security
     * @param error error parameter if any
     * @param flow  "login" or "register" to specify the flow
     * @return BaseResponse with auth token and user info or registration result
     */
    BaseResponse handleGoogleOAuthCallback(String code, String state, String error, String flow);
}
