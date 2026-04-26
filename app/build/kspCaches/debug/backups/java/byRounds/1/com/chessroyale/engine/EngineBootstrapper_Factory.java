package com.chessroyale.engine;

import android.content.Context;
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
public final class EngineBootstrapper_Factory implements Factory<EngineBootstrapper> {
  private final Provider<Context> contextProvider;

  private final Provider<EngineSettingsStore> settingsProvider;

  public EngineBootstrapper_Factory(Provider<Context> contextProvider,
      Provider<EngineSettingsStore> settingsProvider) {
    this.contextProvider = contextProvider;
    this.settingsProvider = settingsProvider;
  }

  @Override
  public EngineBootstrapper get() {
    return newInstance(contextProvider.get(), settingsProvider.get());
  }

  public static EngineBootstrapper_Factory create(Provider<Context> contextProvider,
      Provider<EngineSettingsStore> settingsProvider) {
    return new EngineBootstrapper_Factory(contextProvider, settingsProvider);
  }

  public static EngineBootstrapper newInstance(Context context, EngineSettingsStore settings) {
    return new EngineBootstrapper(context, settings);
  }
}
