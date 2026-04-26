package com.chessroyale.ui.analysis;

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
public final class OracleViewModel_Factory implements Factory<OracleViewModel> {
  private final Provider<DualEngineController> enginesProvider;

  public OracleViewModel_Factory(Provider<DualEngineController> enginesProvider) {
    this.enginesProvider = enginesProvider;
  }

  @Override
  public OracleViewModel get() {
    return newInstance(enginesProvider.get());
  }

  public static OracleViewModel_Factory create(Provider<DualEngineController> enginesProvider) {
    return new OracleViewModel_Factory(enginesProvider);
  }

  public static OracleViewModel newInstance(DualEngineController engines) {
    return new OracleViewModel(engines);
  }
}
