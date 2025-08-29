package com.example.myapplication.data.network

import android.os.Build
import okhttp3.CertificatePinner
import okhttp3.Interceptor
import okhttp3.Response
import java.security.cert.CertificateException
import javax.inject.Inject
import javax.net.ssl.SSLPeerUnverifiedException

class SecurityInterceptor @Inject constructor() : Interceptor {
    
    companion object {
        private const val MAX_RETRY_COUNT = 3
        private const val USER_AGENT_PREFIX = "WeatherApp/1.0 (Android "
    }
    
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        
        // Add security headers
        val userAgent = "$USER_AGENT_PREFIX${Build.VERSION.RELEASE})"
        val request = originalRequest.newBuilder()
            .header("User-Agent", userAgent)
            .header("X-Requested-With", "XMLHttpRequest")
            .removeHeader("Cookie")
            .removeHeader("Set-Cookie")
            .build()
        
        var response: Response? = null
        var retryCount = 0
        
        while (retryCount < MAX_RETRY_COUNT) {
            try {
                response = chain.proceed(request)
                
                // Check for suspicious response patterns
                if (response.code == 401) {
                    // Handle unauthorized access
                    throw SecurityException("Unauthorized access detected")
                }
                
                // Remove sensitive headers from response
                response = response.newBuilder()
                    .removeHeader("Set-Cookie")
                    .removeHeader("Server")
                    .build()
                
                break
            } catch (e: SSLPeerUnverifiedException) {
                // SSL verification failed
                throw SecurityException("SSL certificate verification failed", e)
            } catch (e: CertificateException) {
                // Certificate validation failed
                throw SecurityException("Certificate validation failed", e)
            } catch (e: Exception) {
                retryCount++
                if (retryCount >= MAX_RETRY_COUNT) {
                    throw e
                }
            }
        }
        
        return response ?: throw IllegalStateException("Failed to get response")
    }
}