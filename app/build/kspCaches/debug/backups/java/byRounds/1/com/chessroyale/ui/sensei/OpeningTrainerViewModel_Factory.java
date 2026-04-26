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
public final class OpeningTrainerViewModel_Factory implements Factory<OpeningTrainerViewModel> {
  private final Provider<DualEngineController> enginesProvider;

  public OpeningTrainerViewModel_Factory(Provider<DualEngineController> enginesProvider) {
    this.enginesProvider = enginesProvider;
  }

  @Override
  public OpeningTrainerViewModel get() {
    return newInstance(enginesProvider.get());
  }

  public static OpeningTrainerViewModel_Factory create(
      Provider<DualEngineController> enginesProvider) {
    return new OpeningTrainerViewModel_Factory(enginesProvider);
  }

  public static OpeningTrainerViewModel newInstance(DualEngineController engines) {
    return new OpeningTrainerViewModel(engines);
  }
}
