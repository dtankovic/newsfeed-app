package etf.ri.rma.newsfeedapp.data.network

import etf.ri.rma.newsfeedapp.data.network.api.ImagaApiService
import etf.ri.rma.newsfeedapp.data.network.api.NewsApiService
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class TestS3PripremljenRetrofit {

    fun getNewsDAOwithBaseURL(baseURL: String, httpClient: OkHttpClient): NewsDAO {
        val newClient = httpClient.newBuilder()
            .addInterceptor(ApiKeyInterceptor("test123")) // Dodaj API key interceptor za test
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(baseURL)
            .client(newClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val newsApiService = retrofit.create(NewsApiService::class.java)
        val newsDAO = NewsDAO()
        newsDAO.setApiService(newsApiService)
        return newsDAO
    }

    fun getImaggaDAOwithBaseURL(baseURL: String, httpClient: OkHttpClient): ImagaDAO {
        val retrofit = Retrofit.Builder()
            .baseUrl(baseURL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val imagaApiService = retrofit.create(ImagaApiService::class.java)
        val imagaDAO = ImagaDAO()
        imagaDAO.setApiService(imagaApiService)
        return imagaDAO
    }
}
