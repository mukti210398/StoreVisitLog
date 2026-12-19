package com.storewizard.sync

import com.storewizard.di.NetworkModule
import dagger.Component
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Singleton
@Component(modules = [NetworkModule::class])
interface TestNetworkComponent {
    fun client(): OkHttpClient
    fun retrofit(): Retrofit
    fun converter(): GsonConverterFactory
    fun api(): VisitApi
}

class NetworkModuleTest {
    @Test fun networkInstancesAreSharedWithinGraph() {
        val graph = DaggerTestNetworkComponent.create()
        assertSame(graph.client(), graph.client())
        assertSame(graph.retrofit(), graph.retrofit())
        assertSame(graph.converter(), graph.converter())
        assertSame(graph.api(), graph.api())
        assertSame(graph.client(), graph.retrofit().callFactory())
        assertEquals(10_000, graph.client().connectTimeoutMillis)
        assertEquals(10_000, graph.client().readTimeoutMillis)
        assertEquals(10_000, graph.client().writeTimeoutMillis)
        graph.retrofit().newBuilder().validateEagerly(true).build().create(VisitApi::class.java)
    }
}
