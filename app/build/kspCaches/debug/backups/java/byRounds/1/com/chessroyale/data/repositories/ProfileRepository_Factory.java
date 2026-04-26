package com.chessroyale.data.repositories;

import com.chessroyale.api.ChessRoyaleApi;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class ProfileRepository_Factory implements Factory<ProfileRepository> {
  private final Provider<ChessRoyaleApi> apiProvider;

  public ProfileRepository_Factory(Provider<ChessRoyaleApi> apiProvider) {
    this.apiProvider = apiProvider;
  }

  @Override
  public ProfileRepository get() {
    return newInstance(apiProvider.get());
  }

  public static ProfileRepository_Factory create(Provider<ChessRoyaleApi> apiProvider) {
    return new ProfileRepository_Factory(apiProvider);
  }

  public static ProfileRepository newInstance(ChessRoyaleApi api) {
    return new ProfileRepository(api);
  }
}
