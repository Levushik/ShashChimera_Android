package com.chessroyale.api;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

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
public final class ApiClient_ProvideAuthTokenStoreFactory implements Factory<AuthTokenStore> {
  @Override
  public AuthTokenStore get() {
    return provideAuthTokenStore();
  }

  public static ApiClient_ProvideAuthTokenStoreFactory create() {
    return InstanceHolder.INSTANCE;
  }

  public static AuthTokenStore provideAuthTokenStore() {
    return Preconditions.checkNotNullFromProvides(ApiClient.INSTANCE.provideAuthTokenStore());
  }

  private static final class InstanceHolder {
    private static final ApiClient_ProvideAuthTokenStoreFactory INSTANCE = new ApiClient_ProvideAuthTokenStoreFactory();
  }
}
