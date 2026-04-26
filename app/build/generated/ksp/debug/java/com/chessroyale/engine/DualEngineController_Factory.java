package com.chessroyale.engine;

import android.content.Context;
import com.chessroyale.api.ChessRoyaleApi;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class DualEngineController_Factory implements Factory<DualEngineController> {
  private final Provider<Context> contextProvider;

  private final Provider<EngineSettingsStore> settingsProvider;

  private final Provider<EngineBootstrapper> bootstrapperProvider;

  private final Provider<ChessRoyaleApi> apiProvider;

  public DualEngineController_Factory(Provider<Context> contextProvider,
      Provider<EngineSettingsStore> settingsProvider,
      Provider<EngineBootstrapper> bootstrapperProvider, Provider<ChessRoyaleApi> apiProvider) {
    this.contextProvider = contextProvider;
    this.settingsProvider = settingsProvider;
    this.bootstrapperProvider = bootstrapperProvider;
    this.apiProvider = apiProvider;
  }

  @Override
  public DualEngineController get() {
    return newInstance(contextProvider.get(), settingsProvider.get(), bootstrapperProvider.get(), apiProvider.get());
  }

  public static DualEngineController_Factory create(Provider<Context> contextProvider,
      Provider<EngineSettingsStore> settingsProvider,
      Provider<EngineBootstrapper> bootstrapperProvider, Provider<ChessRoyaleApi> apiProvider) {
    return new DualEngineController_Factory(contextProvider, settingsProvider, bootstrapperProvider, apiProvider);
  }

  public static DualEngineController newInstance(Context context, EngineSettingsStore settings,
      EngineBootstrapper bootstrapper, ChessRoyaleApi api) {
    return new DualEngineController(context, settings, bootstrapper, api);
  }
}
