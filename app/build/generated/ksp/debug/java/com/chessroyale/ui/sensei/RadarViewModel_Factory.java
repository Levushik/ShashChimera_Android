package com.chessroyale.ui.sensei;

import com.chessroyale.engine.DualEngineController;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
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
public final class RadarViewModel_Factory implements Factory<RadarViewModel> {
  private final Provider<DualEngineController> enginesProvider;

  public RadarViewModel_Factory(Provider<DualEngineController> enginesProvider) {
    this.enginesProvider = enginesProvider;
  }

  @Override
  public RadarViewModel get() {
    return newInstance(enginesProvider.get());
  }

  public static RadarViewModel_Factory create(Provider<DualEngineController> enginesProvider) {
    return new RadarViewModel_Factory(enginesProvider);
  }

  public static RadarViewModel newInstance(DualEngineController engines) {
    return new RadarViewModel(engines);
  }
}
