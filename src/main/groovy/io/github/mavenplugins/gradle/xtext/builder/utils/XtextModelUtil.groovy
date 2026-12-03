/*
 * SPDX-License-Identifier: Apache-2.0
 *
 * Copyright 2020-2026 The XtextBuilder authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.mavenplugins.gradle.xtext.builder.utils

import io.github.mavenplugins.gradle.xtext.plugin.dsl.LanguageDSL
import io.github.mavenplugins.gradle.xtext.plugin.dsl.OutputConfigurationDSL
import org.eclipse.xtext.builder.standalone.ILanguageConfiguration
import org.eclipse.xtext.generator.OutputConfiguration
import org.gradle.api.NamedDomainObjectContainer
import org.gradle.api.file.ProjectLayout

class XtextModelUtil {

    // Never change this value. It is used to determine disabled output configurations.
    // It might be used by existing language implementations.
    static final String DISABLED_XTEXT_OUTPUT_BASE_DIR = "xtext_output_DISABLED"

    static boolean isOutputDirectoryDisabled(String outputDirectory) {
        return outputDirectory == null
                || outputDirectory.isEmpty()
                || outputDirectory.contains("${File.separatorChar}${DISABLED_XTEXT_OUTPUT_BASE_DIR}${File.separatorChar}")
                || outputDirectory.contains("/${DISABLED_XTEXT_OUTPUT_BASE_DIR}/")
    }

    static Set<OutputConfiguration> outputConfigurationsFrom(NamedDomainObjectContainer<OutputConfigurationDSL> outputConfigurations, ProjectLayout gradleProjectLayout) {
        return outputConfigurations.collect { outputConfiguration ->
                outputConfigurationFrom(outputConfiguration, gradleProjectLayout)
        }.toSet()
    }

    static OutputConfiguration outputConfigurationFrom(OutputConfigurationDSL outputConfigurationDSL, ProjectLayout gradleProjectLayout) {
        final boolean isEnabled = outputConfigurationDSL.enabled.get()
        OutputConfiguration ret = new OutputConfiguration(outputConfigurationDSL.name)
        ret.setSetDerivedProperty(isEnabled ? outputConfigurationDSL.setDerivedProperty.get() : false)
        ret.setCanClearOutputDirectory(isEnabled ? outputConfigurationDSL.canClearOutputDirectory.get(): false)
        ret.setCleanUpDerivedResources(isEnabled ? outputConfigurationDSL.cleanUpDerivedResources.get() : false)
        ret.setCreateOutputDirectory(isEnabled ? outputConfigurationDSL.createOutputDirectory.get() : false)
        ret.setDescription(isEnabled ? outputConfigurationDSL.description.get() : "DISABLED output configuration ${outputConfigurationDSL.name}")
        ret.setHideSyntheticLocalVariables(isEnabled ? outputConfigurationDSL.hideSyntheticLocalVariables.get() : false)
        ret.setInstallDslAsPrimarySource(isEnabled ? outputConfigurationDSL.installDslAsPrimarySource.get() : false)
        ret.setKeepLocalHistory(isEnabled ? outputConfigurationDSL.keepLocalHistory.get() : false)
        ret.setOverrideExistingResources(isEnabled ? outputConfigurationDSL.overrideExistingResources.get() : false)
        if (!isEnabled) {
            ret.setOutputDirectory(gradleProjectLayout.buildDirectory.dir(
                    "${DISABLED_XTEXT_OUTPUT_BASE_DIR}/${outputConfigurationDSL.name}").get().asFile.absolutePath)
        } else if (outputConfigurationDSL.outputDirectory.present) {
            ret.setOutputDirectory(outputConfigurationDSL.outputDirectory.get().asFile.absolutePath)
        } else {
            throw new IllegalStateException("Output directory must be configured for enabled output configuration '${outputConfigurationDSL.name}'.")
        }
        if (isEnabled && !outputConfigurationDSL.sourceMappings.get().isEmpty()) {
            ret.setUseOutputPerSourceFolder(true)
            ret.getSourceMappings().addAll(outputConfigurationDSL.sourceMappings.collect {
                sourceMappingFrom(it.get())
            })
        }
        return ret
    }

    static OutputConfiguration.SourceMapping sourceMappingFrom(OutputConfigurationDSL.SourceMappingDSL sourceMappingDSL) {
        OutputConfiguration.SourceMapping ret = new OutputConfiguration.SourceMapping(sourceMappingDSL.sourceFolder.get().asFile.absolutePath)
        ret.setOutputDirectory(sourceMappingDSL.outputDirectory.get().asFile.absolutePath)
        return ret
    }

    static List<ILanguageConfiguration> languageConfigurationsFrom(NamedDomainObjectContainer<LanguageDSL> languages, ProjectLayout gradleProjectLayout) {
        return languages.collect { language ->
            languageConfigurationFrom(language, gradleProjectLayout)
        }
    }

    static ILanguageConfiguration languageConfigurationFrom(LanguageDSL languageDSL, ProjectLayout gradleProjectLayout) {
        LanguageConfiguration ret = new LanguageConfiguration()
        ret.setJavaSupport(languageDSL.javaSupport.get())
        ret.setSetup(languageDSL.setup.get())
        ret.setOutputConfigurations(outputConfigurationsFrom(languageDSL.outputConfigurations, gradleProjectLayout))
        return ret
    }

    /**
     * @author Dennis Huebner - Initial contribution and API
     *
     */
    static class LanguageConfiguration implements ILanguageConfiguration {

        /**
         * whether this language links or produces Java types
         * @property
         */
        private boolean javaSupport = true;

        /**
         * @property
         * @required
         */
        private String setup;

        /**
         * @property
         */
        private Set<OutputConfiguration> outputConfigurations;

        @Override
        String getSetup() {
            return setup
        }

        void setSetup(String setup) {
            this.setup = setup
        }

        @Override
        Set<OutputConfiguration> getOutputConfigurations() {
            return outputConfigurations
        }

        void setOutputConfigurations(Set<OutputConfiguration> outputConfigurations) {
            this.outputConfigurations = outputConfigurations
        }

        @Override
        boolean isJavaSupport() {
            return javaSupport
        }

        void setJavaSupport(boolean javaSupport) {
            this.javaSupport = javaSupport
        }

    }
}
