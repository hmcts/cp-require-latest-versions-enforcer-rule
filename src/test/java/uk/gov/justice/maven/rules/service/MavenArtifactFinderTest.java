package uk.gov.justice.maven.rules.service;

import org.apache.maven.artifact.Artifact;
import org.apache.maven.artifact.DefaultArtifact;
import org.apache.maven.artifact.handler.DefaultArtifactHandler;
import org.apache.maven.artifact.metadata.ArtifactMetadataRetrievalException;
import org.apache.maven.artifact.metadata.ArtifactMetadataSource;
import org.apache.maven.artifact.repository.ArtifactRepository;
import org.apache.maven.artifact.repository.MavenArtifactRepository;
import org.apache.maven.artifact.resolver.ArtifactResolutionRequest;
import org.apache.maven.artifact.resolver.ArtifactResolutionResult;
import org.apache.maven.artifact.resolver.ArtifactResolver;
import org.apache.maven.artifact.versioning.ArtifactVersion;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.apache.maven.model.Dependency;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static java.util.Arrays.asList;
import static java.util.Collections.singleton;
import static java.util.stream.Collectors.toList;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MavenArtifactFinderTest {

    private static final String GROUP_ID = "uk.gov.moj.cpp.usersgroups";
    private static final String ARTIFACT_ID = "usersgroups-query-api";
    private static final String CLASSIFIER = "raml";
    private static final String SCOPE = "compile";
    private static final String TYPE = "jar";
    private static final String JAVA_17_VERSION_IN_USE = "17.104.50";
    private static final String LATEST_JAVA_17_RELEASE = "17.104.51";
    private static final String LATEST_JAVA_25_RELEASE = "25.104.52";

    private ArtifactRepository localRepository;
    private List<ArtifactRepository> remoteRepositories;

    @Mock
    private ArtifactResolver artifactResolver;

    @Mock
    private ArtifactMetadataSource artifactMetadataSource;

    private ArtifactFinder artifactFinder;

    @BeforeEach
    public void createArtifactFinderWithRepositories() {
        localRepository = new MavenArtifactRepository();
        remoteRepositories = asList(new MavenArtifactRepository());
        artifactFinder = new MavenArtifactFinder(artifactResolver, artifactMetadataSource, localRepository, remoteRepositories);
    }

    @Test
    public void shouldResolveTheHighestReleasedVersionWithTheSameMajorVersionIgnoringOtherJavaLinesAndSnapshots() throws Exception {

        givenReleasedVersions("17.103.9", "17.104.49", LATEST_JAVA_17_RELEASE, "17.104.52-SNAPSHOT", LATEST_JAVA_25_RELEASE);
        when(artifactResolver.resolve(any(ArtifactResolutionRequest.class))).thenReturn(new ArtifactResolutionResult());

        artifactFinder.latestArtifactOf(dependencyWithVersion(JAVA_17_VERSION_IN_USE));

        final ArtifactResolutionRequest artifactResolutionRequest = capturedArtifactResolutionRequest();
        assertThat(artifactResolutionRequest.getLocalRepository(), is(localRepository));
        assertThat(artifactResolutionRequest.getRemoteRepositories(), is(remoteRepositories));

        final Artifact artifactToResolve = artifactResolutionRequest.getArtifact();
        assertThat(artifactToResolve.getGroupId(), is(GROUP_ID));
        assertThat(artifactToResolve.getArtifactId(), is(ARTIFACT_ID));
        assertThat(artifactToResolve.getVersion(), is(LATEST_JAVA_17_RELEASE));
        assertThat(artifactToResolve.getClassifier(), is(CLASSIFIER));
        assertThat(artifactToResolve.getType(), is(TYPE));
        assertThat(artifactToResolve.getScope(), is(SCOPE));
    }

    @Test
    public void shouldResolveTheHighestJava25ReleaseForAJava25Dependency() throws Exception {

        givenReleasedVersions(LATEST_JAVA_17_RELEASE, "25.104.40", LATEST_JAVA_25_RELEASE);
        when(artifactResolver.resolve(any(ArtifactResolutionRequest.class))).thenReturn(new ArtifactResolutionResult());

        artifactFinder.latestArtifactOf(dependencyWithVersion("25.104.40"));

        final Artifact artifactToResolve = capturedArtifactResolutionRequest().getArtifact();
        assertThat(artifactToResolve.getVersion(), is(LATEST_JAVA_25_RELEASE));
    }

    @Test
    public void shouldStillResolveANewerMinorVersionOnTheSameMajorLine() throws Exception {

        givenReleasedVersions("17.103.5", "17.103.9", LATEST_JAVA_17_RELEASE, LATEST_JAVA_25_RELEASE);
        when(artifactResolver.resolve(any(ArtifactResolutionRequest.class))).thenReturn(new ArtifactResolutionResult());

        artifactFinder.latestArtifactOf(dependencyWithVersion("17.103.5"));

        final Artifact artifactToResolve = capturedArtifactResolutionRequest().getArtifact();
        assertThat(artifactToResolve.getVersion(), is(LATEST_JAVA_17_RELEASE));
    }

    @Test
    public void shouldFindNothingIfThereIsNoReleasedVersionWithTheSameMajorVersion() throws Exception {

        givenReleasedVersions(LATEST_JAVA_25_RELEASE);

        final Optional<Artifact> latestArtifact = artifactFinder.latestArtifactOf(dependencyWithVersion(LATEST_JAVA_17_RELEASE));

        assertThat(latestArtifact.isPresent(), is(false));
        verifyNoInteractions(artifactResolver);
    }

    @Test
    public void shouldReturnResolvedArtifact() throws Exception {

        final ArtifactResolutionResult artifactResolutionResult = new ArtifactResolutionResult();
        final Artifact resolvedArtifact = new DefaultArtifact(GROUP_ID, ARTIFACT_ID, LATEST_JAVA_17_RELEASE, SCOPE, TYPE, CLASSIFIER, new DefaultArtifactHandler(TYPE));
        artifactResolutionResult.setArtifacts(singleton(resolvedArtifact));

        givenReleasedVersions(LATEST_JAVA_17_RELEASE);
        when(artifactResolver.resolve(any(ArtifactResolutionRequest.class))).thenReturn(artifactResolutionResult);

        final Optional<Artifact> latestArtifact = artifactFinder.latestArtifactOf(dependencyWithVersion(JAVA_17_VERSION_IN_USE));

        assertThat(latestArtifact.get(), is(resolvedArtifact));
    }

    @Test
    public void shouldFailWithTheArtifactNameIfTheReleasedVersionsCannotBeRead() throws Exception {

        final ArtifactMetadataRetrievalException artifactMetadataRetrievalException = new ArtifactMetadataRetrievalException("Artifactory unavailable");
        when(artifactMetadataSource.retrieveAvailableVersions(any(Artifact.class), eq(localRepository), eq(remoteRepositories)))
                .thenThrow(artifactMetadataRetrievalException);

        final Dependency dependency = dependencyWithVersion(JAVA_17_VERSION_IN_USE);
        final IllegalStateException illegalStateException = assertThrows(IllegalStateException.class, () -> artifactFinder.latestArtifactOf(dependency));

        assertThat(illegalStateException.getMessage(), is("Failed to read the released versions of 'uk.gov.moj.cpp.usersgroups:usersgroups-query-api'"));
        assertThat(illegalStateException.getCause(), is(artifactMetadataRetrievalException));
    }

    private void givenReleasedVersions(final String... versions) throws Exception {
        final List<ArtifactVersion> artifactVersions = asList(versions).stream()
                .map(DefaultArtifactVersion::new)
                .collect(toList());
        when(artifactMetadataSource.retrieveAvailableVersions(any(Artifact.class), eq(localRepository), eq(remoteRepositories)))
                .thenReturn(artifactVersions);
    }

    private ArtifactResolutionRequest capturedArtifactResolutionRequest() {
        final ArgumentCaptor<ArtifactResolutionRequest> artifactResolutionRequestCaptor = ArgumentCaptor.forClass(ArtifactResolutionRequest.class);
        verify(artifactResolver).resolve(artifactResolutionRequestCaptor.capture());
        return artifactResolutionRequestCaptor.getValue();
    }

    private Dependency dependencyWithVersion(final String version) {
        final Dependency dependency = new Dependency();
        dependency.setGroupId(GROUP_ID);
        dependency.setArtifactId(ARTIFACT_ID);
        dependency.setVersion(version);
        dependency.setClassifier(CLASSIFIER);
        dependency.setScope(SCOPE);
        dependency.setType(TYPE);
        return dependency;
    }
}
