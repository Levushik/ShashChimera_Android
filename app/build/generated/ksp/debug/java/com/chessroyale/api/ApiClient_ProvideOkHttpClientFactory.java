package com.chessroyale.api;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
import okhttp3.OkHttpClient;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava"
})
public final class ApiClient_ProvideOkHttpClientFactory implements Factory<OkHttpClient> {
  private final Provider<AuthTokenStore> tokenStoreProvider;

  public ApiClient_ProvideOkHttpClientFactory(Provider<AuthTokenStore> tokenStoreProvider) {
    this.tokenStoreProvider = tokenStoreProvider;
  }

  @Override
  public OkHttpClient get() {
    return provideOkHttpClient(tokenStoreProvider.get());
  }

  public static ApiClient_ProvideOkHttpClientFactory create(
      Provider<AuthTokenStore> tokenStoreProvider) {
    return new ApiClient_ProvideOkHttpClientFactory(tokenStoreProvider);
  }

  public static OkHttpClient provideOkHttpClient(AuthTokenStore tokenStore) {
    return Preconditions.checkNotNullFromProvides(ApiClient.INSTANCE.provideOkHttpClient(tokenStore));
  }
}
