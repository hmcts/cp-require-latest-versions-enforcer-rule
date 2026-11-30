package uk.gov.justice.maven.rules.service;

import net.diibadaaba.zipdiff.Differences;
import org.apache.maven.artifact.Artifact;
import org.apache.maven.artifact.DefaultArtifact;
import org.apache.maven.artifact.handler.DefaultArtifactHandler;
import org.apache.maven.model.Dependency;
import org.apache.maven.model.Plugin;
import org.apache.maven.plugin.logging.Log;
import org.apache.maven.project.MavenProject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.File;
import java.util.Optional;

import static java.util.Collections.emptyList;
import static java.util.Collections.singletonList;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PluginDependencyVersionCheckingServiceTest {

    private static final String RAML = "raml";
    private static final String UP_TO_DATE_VERSION = "3.2.1";
    private static final String NOT_USED = "not_used";

    @Mock
    private ArtifactFinder artifactFinder;

    @Mock
    private ArtifactComparator artifactComparator;

    @Mock
    private Log log;

    @Mock
    private File file;

    @Mock
    private File file2;

    @Mock
    private MavenProject mavenProject;

    @Mock
    private CheckablePlugins checkablePlugins;

    private PluginDependencyVersionCheckingService pluginDependencyVersionCheckingService;

    @BeforeEach
    void setUp() {
        this.pluginDependencyVersionCheckingService = new PluginDependencyVersionCheckingService(checkablePlugins, new VersionValidator());
    }

    @Test
    public void shouldPassWhenNoPluginsFound() throws Exception {

        when(mavenProject.getBuildPlugins()).thenReturn(emptyList());

        pluginDependencyVersionCheckingService.checkVersionMismatches(mavenProject, artifactFinder, artifactComparator, log);

        verifyNoInteractions(artifactFinder);
    }

    @Test
    public void shouldDoNothingWhenRamlMavenPluginHasNoDependencies() throws Exception {

        when(mavenProject.getBuildPlugins()).thenReturn(singletonList(ramlPlugin()));

        pluginDependencyVersionCheckingService.checkVersionMismatches(mavenProject, artifactFinder, artifactComparator, log);

        verifyNoInteractions(artifactFinder);
    }

    @Test
    public void shouldPassWhenRamlMavenPluginHasDependenciesWithoutClassifier() throws Exception {

        checkableRamlPluginWith(dependencyWithVersion("1.1"));

        pluginDependencyVersionCheckingService.checkVersionMismatches(mavenProject, artifactFinder, artifactComparator, log);

        verifyNoInteractions(artifactFinder);
    }

    @Test
    public void shouldPassWhenRamlMavenPluginHasDependenciesWithAClassifierOtherThanRaml() throws Exception {

        final Dependency dependency = dependencyWithVersion("1.1");
        dependency.setClassifier("sources");
        checkableRamlPluginWith(dependency);

        pluginDependencyVersionCheckingService.checkVersionMismatches(mavenProject, artifactFinder, artifactComparator, log);

        verifyNoInteractions(artifactFinder);
    }

    @Test
    public void shouldPassWhenRamlMavenPluginHasRamlDependenciesWithoutAVersion() throws Exception {

        final Dependency dependency = new Dependency();
        dependency.setGroupId("xyz");
        dependency.setArtifactId("a");
        dependency.setClassifier(RAML);
        checkableRamlPluginWith(dependency);

        pluginDependencyVersionCheckingService.checkVersionMismatches(mavenProject, artifactFinder, artifactComparator, log);

        verifyNoInteractions(artifactFinder);
    }

    @Test
    public void shouldPassWhenRamlMavenPluginHasRamlDependenciesWithVersionsUpToDate() throws Exception {

        final Dependency dependency = dependencyWithVersion(UP_TO_DATE_VERSION);
        dependency.setClassifier(RAML);
        checkableRamlPluginWith(dependency);
        when(artifactFinder.latestArtifactOf(dependency)).thenReturn(artifactOf(UP_TO_DATE_VERSION));

        pluginDependencyVersionCheckingService.checkVersionMismatches(mavenProject, artifactFinder, artifactComparator, log);

        verifyNoInteractions(artifactComparator);
    }

    @Test
    public void shouldPassWhenLastVersionNotFound() throws Exception {

        final Dependency dependency = dependencyWithVersion(UP_TO_DATE_VERSION);
        dependency.setClassifier(RAML);
        checkableRamlPluginWith(dependency);
        when(artifactFinder.latestArtifactOf(dependency)).thenReturn(Optional.empty());

        pluginDependencyVersionCheckingService.checkVersionMismatches(mavenProject, artifactFinder, artifactComparator, log);

        verifyNoInteractions(artifactComparator);
    }

    @Test
    public void shouldThrowRuleExceptionWhenRamlMavenPluginHasRamlDependenciesWithVersionsNotUpToDate() throws Exception {

        final Plugin ramlPlugin = ramlPlugin();
        final String version = "2.0.187";
        final String latestVersion = "2.0.188";

        final Dependency dependency = dependencyWithVersion(version);
        dependency.setClassifier(RAML);
        ramlPlugin.addDependency(dependency);

        when(mavenProject.getBuildPlugins()).thenReturn(singletonList(ramlPlugin));
        when(checkablePlugins.isCheckablePlugin(ramlPlugin)).thenReturn(true);
        when(artifactFinder.latestArtifactOf(dependency)).thenReturn(artifactOf(latestVersion, file2));
        when(artifactFinder.artifactOf(dependency)).thenReturn(artifactOf(version, file));
        when(artifactComparator.findDifferences(file, file2)).thenReturn(Optional.of(new Differences()));

        final RuleException e = assertThrows(RuleException.class, () -> pluginDependencyVersionCheckingService.checkVersionMismatches(mavenProject, artifactFinder, artifactComparator, log));
        assertThat(e.getMessage(), containsString("Rule has failed as found higher released versions of dependencies:"));
    }

    @Test
    public void shouldPassWhenRamlMavenPluginHasRamlDependenciesWithVersionsNotUpToDateButButAreSnapshots() throws Exception {

        final Dependency dependency = dependencyWithVersion("2.0.187-SNAPSHOT");
        dependency.setClassifier(RAML);
        checkableRamlPluginWith(dependency);

        pluginDependencyVersionCheckingService.checkVersionMismatches(mavenProject, artifactFinder, artifactComparator, log);

        verifyNoInteractions(artifactFinder);
    }

    private void checkableRamlPluginWith(final Dependency dependency) {
        final Plugin ramlPlugin = ramlPlugin();
        ramlPlugin.addDependency(dependency);
        when(mavenProject.getBuildPlugins()).thenReturn(singletonList(ramlPlugin));
        when(checkablePlugins.isCheckablePlugin(ramlPlugin)).thenReturn(true);
    }

    private Optional<Artifact> artifactOf(final String version) {
        return Optional.of(new DefaultArtifact(NOT_USED, NOT_USED, version, NOT_USED, NOT_USED, NOT_USED, new DefaultArtifactHandler(NOT_USED)));
    }

    private Optional<Artifact> artifactOf(final String version, final File file) {
        final DefaultArtifact artifact = new DefaultArtifact(NOT_USED, NOT_USED, version, NOT_USED, NOT_USED, NOT_USED, new DefaultArtifactHandler(NOT_USED));
        artifact.setFile(file);
        return Optional.of(artifact);
    }

    private Plugin ramlPlugin() {
        final Plugin plugin = new Plugin();
        plugin.setArtifactId("raml-maven-plugin");
        return plugin;
    }

    private Dependency dependencyWithVersion(String version) {
        final Dependency ramlDep = new Dependency();
        ramlDep.setArtifactId("a");
        ramlDep.setVersion(version);
        ramlDep.setGroupId("xyz");
        return ramlDep;
    }
}
