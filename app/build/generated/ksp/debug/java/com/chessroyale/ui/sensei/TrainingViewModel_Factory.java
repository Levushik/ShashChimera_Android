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
public final class TrainingViewModel_Factory implements Factory<TrainingViewModel> {
  private final Provider<DualEngineController> enginesProvider;

  public TrainingViewModel_Factory(Provider<DualEngineController> enginesProvider) {
    this.enginesProvider = enginesProvider;
  }

  @Override
  public TrainingViewModel get() {
    return newInstance(enginesProvider.get());
  }

  public static TrainingViewModel_Factory create(Provider<DualEngineController> enginesProvider) {
    return new TrainingViewModel_Factory(enginesProvider);
  }

  public static TrainingViewModel newInstance(DualEngineController engines) {
    return new TrainingViewModel(engines);
  }
}
