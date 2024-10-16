package uk.gov.justice.maven.rules.service;

import org.apache.maven.artifact.Artifact;
import org.apache.maven.artifact.DefaultArtifact;
import org.apache.maven.model.Dependency;
import org.apache.maven.plugin.logging.Log;
import org.apache.maven.project.MavenProject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static java.util.Optional.of;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class DependencyVersionCheckingServiceTest {

    private final DependencyVersionCheckingService dependencyVersionCheckingService = new DependencyVersionCheckingService(new VersionValidator());

    @Nested
    class DependencyVersionMismatchTest {

        private MavenProject mavenProject;
        private Dependency frameworkCoreDependency;
        private Dependency commonCoreDomainDependency;
        private ArtifactFinder artifactFinder;
        private Log log;

        @BeforeEach
        void setUp() {
            mavenProject = new MavenProject();
            frameworkCoreDependency = new Dependency();
            frameworkCoreDependency.setArtifactId("framework-core");
            frameworkCoreDependency.setVersion("0.9.0");
            commonCoreDomainDependency = new Dependency();
            commonCoreDomainDependency.setArtifactId("common-core-domain");
            commonCoreDomainDependency.setVersion("0.9.0");
            mavenProject.setDependencies(List.of(frameworkCoreDependency, commonCoreDomainDependency));
            artifactFinder = mock(ArtifactFinder.class);
            log = mock(Log.class);
        }

        @Test
        void shouldThrowErrorWhenGivenArtifactVersionIsNotLatestReleasedVersion() {
            final List<String> artifactIdsToVerify = List.of("framework-core", "common-core-domain");
            final Artifact latestReleaseFrameworkArtifact = mock(Artifact.class);
            final Artifact latestReleaseCommonCoreDomainArtifact = mock(Artifact.class);
            when(artifactFinder.latestArtifactOf(frameworkCoreDependency)).thenReturn(of(latestReleaseFrameworkArtifact));
            when(artifactFinder.latestArtifactOf(commonCoreDomainDependency)).thenReturn(of(latestReleaseCommonCoreDomainArtifact));
            when(latestReleaseFrameworkArtifact.getVersion()).thenReturn("1.0.0");
            when(latestReleaseCommonCoreDomainArtifact.getVersion()).thenReturn("1.0.1");

            final RuleException e = assertThrows(RuleException.class, () -> dependencyVersionCheckingService.checkDependenciesVersionMismatches(mavenProject, artifactFinder, artifactIdsToVerify, log));

            assertThat(e.getMessage(), is("Rule has failed as found higher released versions of dependencies:\n"));
            assertThat(e.getError().size(), is(2));
            assertThat(e.getError().get(0).toString(), is("Error{\n    dependency=Dependency {groupId=null, artifactId=framework-core, version=0.9.0, type=jar}\n    , releasedVersion='1.0.0'\n}\n"));
            assertThat(e.getError().get(1).toString(), is("Error{\n    dependency=Dependency {groupId=null, artifactId=common-core-domain, version=0.9.0, type=jar}\n    , releasedVersion='1.0.1'\n}\n"));
        }

        @Test
        void shouldHandleMultipleArtifactsAndVerifyForLatestReleaseVersion() {
            final List<String> artifactIdsToVerify = List.of("common-core-domain");
            final Artifact latestReleasedArtifact = mock(Artifact.class);
            when(artifactFinder.latestArtifactOf(commonCoreDomainDependency)).thenReturn(of(latestReleasedArtifact));
            when(latestReleasedArtifact.getVersion()).thenReturn("1.0.0");

            final RuleException e = assertThrows(RuleException.class, () -> dependencyVersionCheckingService.checkDependenciesVersionMismatches(mavenProject, artifactFinder, artifactIdsToVerify, log));

            assertThat(e.getMessage(), is("Rule has failed as found higher released versions of dependencies:\n"));
            assertThat(e.getError().size(), is(1));
            assertThat(e.getError().get(0).toString(), is("Error{\n    dependency=Dependency {groupId=null, artifactId=common-core-domain, version=0.9.0, type=jar}\n    , releasedVersion='1.0.0'\n}\n"));
        }

        @Test
        void shouldNotThrowErrorWhenGivenArtifactVersionIsLatestReleasedVersion() {
            final List<String> artifactIdsToVerify = List.of("common-core-domain");
            final Artifact latestReleasedArtifact = mock(Artifact.class);
            when(artifactFinder.latestArtifactOf(any())).thenReturn(of(latestReleasedArtifact));
            when(latestReleasedArtifact.getVersion()).thenReturn("0.9.0");

            dependencyVersionCheckingService.checkDependenciesVersionMismatches(mavenProject, artifactFinder, artifactIdsToVerify, log);

            verify(artifactFinder).latestArtifactOf(commonCoreDomainDependency);
        }

        @Test
        void shouldNotFetchLatestVersionIfProjectDoesNotContainGivenArtifact() {
            dependencyVersionCheckingService.checkDependenciesVersionMismatches(mavenProject, artifactFinder, List.of("non-existing-artifactId"), log);

            verifyNoInteractions(artifactFinder);
        }
    }

    @Nested
    class ServiceParentVersionMismatchTest {

        private ArtifactFinder artifactFinder;
        private Log log;

        @BeforeEach
        void setUp() {
            artifactFinder = mock(ArtifactFinder.class);
            log = mock(Log.class);
        }

        @Test
        void shouldThrowErrorWhenServiceParentVersionIsNotLatestReleasedVersion() {
            final MavenProject mavenProject = new MavenProject();
            final Artifact serviceParentArtifact = new DefaultArtifact("groupId", "service-parent-pom", "0.9.0", "compile", "pom", "", null);
            mavenProject.setParentArtifact(serviceParentArtifact);
            final Artifact latestReleaseServiceParentArtifact = mock(Artifact.class);
            when(artifactFinder.latestArtifactOf(any())).thenReturn(of(latestReleaseServiceParentArtifact));
            when(latestReleaseServiceParentArtifact.getVersion()).thenReturn("1.0.0");

            final RuleException e = assertThrows(RuleException.class, () -> dependencyVersionCheckingService.checkServiceParentPomVersionMismatches(mavenProject, artifactFinder, log));

            assertThat(e.getMessage(), is("Rule has failed as found higher released version of service-parent-pom:\n"));
            assertThat(e.getError().size(), is(1));
            assertThat(e.getError().get(0).toString(), is("Error{\n    dependency=Dependency {groupId=groupId, artifactId=service-parent-pom, version=0.9.0, type=pom}\n    , releasedVersion='1.0.0'\n}\n"));
        }

        @Test
        void shouldNotThrowErrorWhenServiceParentMajorMinorVersionIsLatestReleasedMajorMinorVersion() {
            final MavenProject mavenProject = new MavenProject();
            final Artifact serviceParentArtifact = new DefaultArtifact("groupId", "service-parent-pom", "1.0.0", "compile", "pom", "", null);
            mavenProject.setParentArtifact(serviceParentArtifact);
            final Artifact latestReleaseServiceParentArtifact = mock(Artifact.class);
            when(artifactFinder.latestArtifactOf(any())).thenReturn(of(latestReleaseServiceParentArtifact));
            when(latestReleaseServiceParentArtifact.getVersion()).thenReturn("1.0.100");

            dependencyVersionCheckingService.checkServiceParentPomVersionMismatches(mavenProject, artifactFinder, log);

            verify(artifactFinder).latestArtifactOf(argThat(actualDependency -> {
                assertThat(actualDependency.getGroupId(), is("groupId"));
                assertThat(actualDependency.getArtifactId(), is("service-parent-pom"));
                assertThat(actualDependency.getVersion(), is("1.0.0"));
                assertThat(actualDependency.getScope(), is("compile"));
                assertThat(actualDependency.getType(), is("pom"));
                assertThat(actualDependency.getClassifier(), is(""));
                return true;
            }));
        }

        @Test
        void shouldNotFetchLatestVersionIfProjectDoesNotExtendFromServiceParent() {
            final MavenProject mavenProject = new MavenProject();
            final Artifact serviceParentArtifact = new DefaultArtifact("groupId", "non-service-parent-pom", "1.0.0", "compile", "pom", "", null);
            mavenProject.setParentArtifact(serviceParentArtifact);

            dependencyVersionCheckingService.checkServiceParentPomVersionMismatches(mavenProject, artifactFinder, log);

            verifyNoInteractions(artifactFinder);
        }
    }
}