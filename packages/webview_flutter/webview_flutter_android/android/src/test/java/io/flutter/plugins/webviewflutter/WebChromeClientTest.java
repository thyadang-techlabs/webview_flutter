// Copyright 2013 The Flutter Authors
// Use of this source code is governed by a BSD-style license that can be
// found in the LICENSE file.

package io.flutter.plugins.webviewflutter;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import android.net.Uri;
import android.os.Message;
import android.view.View;
import android.webkit.ConsoleMessage;
import android.webkit.GeolocationPermissions;
import android.webkit.JsPromptResult;
import android.webkit.JsResult;
import android.webkit.PermissionRequest;
import android.webkit.WebBackForwardList;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebView.WebViewTransport;
import android.webkit.WebViewClient;
import io.flutter.plugins.webviewflutter.WebChromeClientProxyApi.WebChromeClientImpl;
import kotlin.Result;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

public class WebChromeClientTest {
  @Test
  public void onProgressChanged() {
    final WebChromeClientProxyApi mockApi = mock(WebChromeClientProxyApi.class);
    when(mockApi.getPigeonRegistrar()).thenReturn(new TestProxyApiRegistrar());

    final WebChromeClientImpl instance = new WebChromeClientImpl(mockApi);
    final android.webkit.WebView webView = mock(WebView.class);
    final Long progress = 0L;
    instance.onProgressChanged(webView, progress.intValue());

    verify(mockApi).onProgressChanged(eq(instance), eq(webView), eq(progress), any());
  }

  @Test
  public void onCreateWindow() {
    final WebView mockOnCreateWindowWebView = mock(WebView.class);

    // Create a fake message to transport requests to onCreateWindowWebView.
    final Message message = new Message();
    message.obj = mock(WebViewTransport.class);

    final WebChromeClientProxyApi mockApi = mock(WebChromeClientProxyApi.class);
    final WebChromeClientImpl instance = new WebChromeClientImpl(mockApi);

    final WebViewClient mockWebViewClient = mock(WebViewClient.class);
    final WebView mockWebView = mock(WebView.class);
    instance.setWebViewClient(mockWebViewClient);
    assertTrue(instance.onCreateWindow(mockWebView, message, mockOnCreateWindowWebView));

    /// Capture the WebViewClient used with onCreateWindow WebView.
    final ArgumentCaptor<WebViewClient> webViewClientCaptor =
        ArgumentCaptor.forClass(WebViewClient.class);
    verify(mockOnCreateWindowWebView).setWebViewClient(webViewClientCaptor.capture());
    final WebViewClient onCreateWindowWebViewClient = webViewClientCaptor.getValue();
    assertNotNull(onCreateWindowWebViewClient);

    /// Create a WebResourceRequest with a Uri.
    final WebResourceRequest mockRequest = mock(WebResourceRequest.class);
    when(mockRequest.getUrl()).thenReturn(mock(Uri.class));
    when(mockRequest.getUrl().toString()).thenReturn("https://www.google.com");

    // Test when the forwarding WebViewClient is overriding all url loading.
    when(mockWebViewClient.shouldOverrideUrlLoading(any(), any(WebResourceRequest.class)))
        .thenReturn(true);
    assertTrue(
        onCreateWindowWebViewClient.shouldOverrideUrlLoading(
            mockOnCreateWindowWebView, mockRequest));
    verify(mockWebView, never()).loadUrl(any());

    // Test when the forwarding WebViewClient is NOT overriding all url loading.
    when(mockWebViewClient.shouldOverrideUrlLoading(any(), any(WebResourceRequest.class)))
        .thenReturn(false);
    assertTrue(
        onCreateWindowWebViewClient.shouldOverrideUrlLoading(
            mockOnCreateWindowWebView, mockRequest));
    verify(mockWebView).loadUrl("https://www.google.com");
  }

  @Test
  public void onPermissionRequest() {
    final WebChromeClientProxyApi mockApi = mock(WebChromeClientProxyApi.class);
    when(mockApi.getPigeonRegistrar()).thenReturn(new TestProxyApiRegistrar());

    final WebChromeClientImpl instance = new WebChromeClientImpl(mockApi);
    final android.webkit.PermissionRequest request = mock(PermissionRequest.class);
    instance.onPermissionRequest(request);

    verify(mockApi).onPermissionRequest(eq(instance), eq(request), any());
  }

  @Test
  public void onShowCustomView() {
    final WebChromeClientProxyApi mockApi = mock(WebChromeClientProxyApi.class);
    when(mockApi.getPigeonRegistrar()).thenReturn(new TestProxyApiRegistrar());

    final WebChromeClientImpl instance = new WebChromeClientImpl(mockApi);
    final android.view.View view = mock(View.class);
    final android.webkit.WebChromeClient.CustomViewCallback callback =
        mock(WebChromeClient.CustomViewCallback.class);
    instance.onShowCustomView(view, callback);

    verify(mockApi).onShowCustomView(eq(instance), eq(view), eq(callback), any());
  }

  @Test
  public void onHideCustomView() {
    final WebChromeClientProxyApi mockApi = mock(WebChromeClientProxyApi.class);
    when(mockApi.getPigeonRegistrar()).thenReturn(new TestProxyApiRegistrar());

    final WebChromeClientImpl instance = new WebChromeClientImpl(mockApi);
    instance.onHideCustomView();

    verify(mockApi).onHideCustomView(eq(instance), any());
  }

  @Test
  public void onGeolocationPermissionsShowPrompt() {
    final WebChromeClientProxyApi mockApi = mock(WebChromeClientProxyApi.class);
    when(mockApi.getPigeonRegistrar()).thenReturn(new TestProxyApiRegistrar());

    final WebChromeClientImpl instance = new WebChromeClientImpl(mockApi);
    final String origin = "myString";
    final android.webkit.GeolocationPermissions.Callback callback =
        mock(GeolocationPermissions.Callback.class);
    instance.onGeolocationPermissionsShowPrompt(origin, callback);

    verify(mockApi)
        .onGeolocationPermissionsShowPrompt(eq(instance), eq(origin), eq(callback), any());
  }

  @Test
  public void onGeolocationPermissionsHidePrompt() {
    final WebChromeClientProxyApi mockApi = mock(WebChromeClientProxyApi.class);
    when(mockApi.getPigeonRegistrar()).thenReturn(new TestProxyApiRegistrar());

    final WebChromeClientImpl instance = new WebChromeClientImpl(mockApi);
    instance.onGeolocationPermissionsHidePrompt();

    verify(mockApi).onGeolocationPermissionsHidePrompt(eq(instance), any());
  }

  @Test
  public void onConsoleMessage() {
    final WebChromeClientProxyApi mockApi = mock(WebChromeClientProxyApi.class);
    when(mockApi.getPigeonRegistrar()).thenReturn(new TestProxyApiRegistrar());

    final WebChromeClientImpl instance = new WebChromeClientImpl(mockApi);
    instance.setReturnValueForOnConsoleMessage(true);
    final android.webkit.ConsoleMessage message = mock(ConsoleMessage.class);
    instance.onConsoleMessage(message);

    verify(mockApi).onConsoleMessage(eq(instance), eq(message), any());
  }

  @Test
  public void onJsAlert() {
    final WebChromeClientProxyApi mockApi = mock(WebChromeClientProxyApi.class);
    when(mockApi.getPigeonRegistrar()).thenReturn(new TestProxyApiRegistrar());

    final WebChromeClientImpl instance = new WebChromeClientImpl(mockApi);
    instance.setReturnValueForOnJsAlert(true);
    final android.webkit.WebView webView = mock(WebView.class);
    final String url = "myString";
    final String message = "myString";
    final JsResult mockJsResult = mock(JsResult.class);
    instance.onJsAlert(webView, url, message, mockJsResult);

    verify(mockApi).onJsAlert(eq(instance), eq(webView), eq(url), eq(message), any());
  }

  @Test
  public void onJsConfirm() {
    final WebChromeClientProxyApi mockApi = mock(WebChromeClientProxyApi.class);
    when(mockApi.getPigeonRegistrar()).thenReturn(new TestProxyApiRegistrar());

    final WebChromeClientImpl instance = new WebChromeClientImpl(mockApi);
    instance.setReturnValueForOnJsConfirm(true);
    final android.webkit.WebView webView = mock(WebView.class);
    final String url = "myString";
    final String message = "myString";
    final JsResult mockJsResult = mock(JsResult.class);
    instance.onJsConfirm(webView, url, message, mockJsResult);

    verify(mockApi).onJsConfirm(eq(instance), eq(webView), eq(url), eq(message), any());
  }

  @Test
  public void onJsPrompt() {
    final WebChromeClientProxyApi mockApi = mock(WebChromeClientProxyApi.class);
    when(mockApi.getPigeonRegistrar()).thenReturn(new TestProxyApiRegistrar());

    final WebChromeClientImpl instance = new WebChromeClientImpl(mockApi);
    instance.setReturnValueForOnJsPrompt(true);
    final android.webkit.WebView webView = mock(WebView.class);
    final String url = "myString";
    final String message = "myString";
    final String defaultValue = "myString";
    final JsPromptResult mockJsPromptResult = mock(JsPromptResult.class);
    instance.onJsPrompt(webView, url, message, defaultValue, mockJsPromptResult);

    verify(mockApi)
        .onJsPrompt(eq(instance), eq(webView), eq(url), eq(message), eq(defaultValue), any());
  }

  /** Registrar whose WebView api creates {@code popup} as the new window. */
  private static ProxyApiRegistrar registrarCreatingPopup(WebView popup) {
    final ProxyApiRegistrar mockRegistrar = mock(ProxyApiRegistrar.class);
    final WebViewProxyApi mockWebViewApi = mock(WebViewProxyApi.class);
    when(mockWebViewApi.pigeon_defaultConstructor()).thenReturn(popup);
    when(mockRegistrar.getPigeonApiWebView()).thenReturn(mockWebViewApi);
    return mockRegistrar;
  }

  @SuppressWarnings("unchecked")
  private static Function1<Result<Unit>, Unit> captureOnCreateWindowCallback(
      WebChromeClientProxyApi mockApi, WebChromeClientImpl instance, WebView view, WebView popup) {
    final ArgumentCaptor<Function1<Result<Unit>, Unit>> captor =
        ArgumentCaptor.forClass(Function1.class);
    verify(mockApi)
        .onCreateWindow(eq(instance), eq(view), eq(popup), eq(false), eq(true), captor.capture());
    return captor.getValue();
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  private static void completeWithFailure(Function1<Result<Unit>, Unit> callback)
      throws Exception {
    final Object failure = kotlin.ResultKt.createFailure(new RuntimeException("failed"));
    final Object boxed =
        Result.class.getDeclaredMethod("box-impl", Object.class).invoke(null, failure);
    ((Function1<Object, Unit>) (Function1) callback).invoke(boxed);
  }

  @Test
  public void onCreateWindowWithoutOptInUsesDefaultHandlingAndDoesNotCallDart() {
    final WebChromeClientProxyApi mockApi = mock(WebChromeClientProxyApi.class);
    final WebChromeClientImpl instance = new WebChromeClientImpl(mockApi);
    final Message message = new Message();
    message.obj = mock(WebViewTransport.class);

    // Without a WebViewClient the secure default path declines to create a window.
    assertFalse(instance.onCreateWindow(mock(WebView.class), false, true, message));
    verifyNoInteractions(mockApi);
  }

  @Test
  public void onCreateWindowWithOptInAsksDartAndDoesNotAttachPopupBeforeReply() {
    final WebView popup = mock(WebView.class);
    final WebView view = mock(WebView.class);
    final WebChromeClientProxyApi mockApi = mock(WebChromeClientProxyApi.class);
    final ProxyApiRegistrar registrar = registrarCreatingPopup(popup);
    when(mockApi.getPigeonRegistrar()).thenReturn(registrar);
    final WebChromeClientImpl instance = new WebChromeClientImpl(mockApi);
    instance.setReturnValueForOnCreateWindow(true);
    final WebViewTransport transport = mock(WebViewTransport.class);
    final Message message = new Message();
    message.obj = transport;

    assertTrue(instance.onCreateWindow(view, false, true, message));

    captureOnCreateWindowCallback(mockApi, instance, view, popup);
    verify(transport, never()).setWebView(any());
  }

  @Test
  public void onCreateWindowWithOptInAttachesPopupToTransportOnSuccess() {
    final WebView popup = mock(WebView.class);
    final WebBackForwardList history = mock(WebBackForwardList.class);
    when(history.getSize()).thenReturn(0);
    when(popup.copyBackForwardList()).thenReturn(history);
    final WebView view = mock(WebView.class);
    final WebChromeClientProxyApi mockApi = mock(WebChromeClientProxyApi.class);
    final ProxyApiRegistrar registrar = registrarCreatingPopup(popup);
    when(mockApi.getPigeonRegistrar()).thenReturn(registrar);
    final WebChromeClientImpl instance = new WebChromeClientImpl(mockApi);
    instance.setReturnValueForOnCreateWindow(true);
    final WebViewTransport transport = mock(WebViewTransport.class);
    final Message message = new Message();
    message.obj = transport;

    instance.onCreateWindow(view, false, true, message);
    ResultCompat.success(
        Unit.INSTANCE, captureOnCreateWindowCallback(mockApi, instance, view, popup));

    verify(transport).setWebView(popup);
    verify(popup, never()).destroy();
  }

  @Test
  public void onCreateWindowWithOptInRejectsAlreadyNavigatedPopup() {
    final WebView popup = mock(WebView.class);
    final WebBackForwardList history = mock(WebBackForwardList.class);
    when(history.getSize()).thenReturn(1);
    when(popup.copyBackForwardList()).thenReturn(history);
    final WebView view = mock(WebView.class);
    final WebChromeClientProxyApi mockApi = mock(WebChromeClientProxyApi.class);
    final ProxyApiRegistrar registrar = registrarCreatingPopup(popup);
    when(mockApi.getPigeonRegistrar()).thenReturn(registrar);
    final WebChromeClientImpl instance = new WebChromeClientImpl(mockApi);
    instance.setReturnValueForOnCreateWindow(true);
    final WebViewTransport transport = mock(WebViewTransport.class);
    final Message message = mock(Message.class);
    message.obj = transport;

    instance.onCreateWindow(view, false, true, message);
    ResultCompat.success(
        Unit.INSTANCE, captureOnCreateWindowCallback(mockApi, instance, view, popup));

    verify(transport, never()).setWebView(popup);
    verify(transport, times(1)).setWebView(null);
    verify(message, times(1)).sendToTarget();
    verify(popup, times(1)).destroy();
  }

  @Test
  public void onCreateWindowWithOptInDestroysPopupOnFailure() throws Exception {
    final WebView popup = mock(WebView.class);
    final WebView view = mock(WebView.class);
    final ProxyApiRegistrar registrar = registrarCreatingPopup(popup);
    final WebChromeClientProxyApi mockApi = mock(WebChromeClientProxyApi.class);
    when(mockApi.getPigeonRegistrar()).thenReturn(registrar);
    final WebChromeClientImpl instance = new WebChromeClientImpl(mockApi);
    instance.setReturnValueForOnCreateWindow(true);
    final WebViewTransport transport = mock(WebViewTransport.class);
    final Message message = mock(Message.class);
    message.obj = transport;

    instance.onCreateWindow(view, false, true, message);
    completeWithFailure(captureOnCreateWindowCallback(mockApi, instance, view, popup));

    verify(popup, times(1)).destroy();
    verify(transport, never()).setWebView(popup);
    verify(transport, times(1)).setWebView(null);
    verify(message, times(1)).sendToTarget();
  }

  @Test
  public void onCloseWindowForwardsToDart() {
    final WebChromeClientProxyApi mockApi = mock(WebChromeClientProxyApi.class);
    final WebChromeClientImpl instance = new WebChromeClientImpl(mockApi);
    final WebView window = mock(WebView.class);

    instance.onCloseWindow(window);

    verify(mockApi).onCloseWindow(eq(instance), eq(window), any());
  }
}
