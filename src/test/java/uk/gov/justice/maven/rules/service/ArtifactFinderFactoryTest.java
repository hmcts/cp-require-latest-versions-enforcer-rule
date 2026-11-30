package uk.gov.justice.maven.rules.service;

import org.apache.maven.artifact.Artifact;
import org.apache.maven.artifact.metadata.ArtifactMetadataSource;
import org.apache.maven.artifact.repository.ArtifactRepository;
import org.apache.maven.artifact.repository.MavenArtifactRepository;
import org.apache.maven.artifact.resolver.ArtifactResolutionRequest;
import org.apache.maven.artifact.resolver.ArtifactResolutionResult;
import org.apache.maven.artifact.resolver.ArtifactResolver;
import org.apache.maven.enforcer.rule.api.EnforcerRuleHelper;
import org.apache.maven.model.Dependency;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.core.IsInstanceOf.instanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ArtifactFinderFactoryTest {

    private static final String NOT_USED = "NOT_USED";

    @Mock
    private EnforcerRuleHelper enforcerRuleHelper;

    @Mock
    private ArtifactResolver artifactResolver;

    @Mock
    private ArtifactMetadataSource artifactMetadataSource;

    private final ArtifactFinderFactory artifactFinderFactory = new ArtifactFinderFactory();

    @Test
    public void shouldProduceArtifactFinderThatReadsReleasedVersionsUsingTheArtifactMetadataSourceAndRepositories() throws Exception {
        final ArtifactRepository localRepository = new MavenArtifactRepository();
        final List<ArtifactRepository> remoteRepositories = asList(new MavenArtifactRepository());

        when(enforcerRuleHelper.evaluate("${localRepository}")).thenReturn(localRepository);
        when(enforcerRuleHelper.evaluate("${project.remoteArtifactRepositories}")).thenReturn(remoteRepositories);
        when(enforcerRuleHelper.getComponent(ArtifactResolver.class)).thenReturn(artifactResolver);
        when(enforcerRuleHelper.getComponent(ArtifactMetadataSource.class)).thenReturn(artifactMetadataSource);
        when(artifactMetadataSource.retrieveAvailableVersions(any(Artifact.class), eq(localRepository), eq(remoteRepositories))).thenReturn(emptyList());

        final ArtifactFinder artifactFinder = artifactFinderFactory.artifactFinderFrom(enforcerRuleHelper);
        artifactFinder.latestArtifactOf(dummyDependency());

        verify(artifactMetadataSource).retrieveAvailableVersions(any(Artifact.class), eq(localRepository), eq(remoteRepositories));
    }

    @Test
    public void shouldProduceArtifactFinderWithResolverAndRepositories() throws Exception {
        final ArtifactRepository localRepository = new MavenArtifactRepository();
        final List<ArtifactRepository> remoteRepositories = asList(new MavenArtifactRepository());

        when(enforcerRuleHelper.evaluate("${localRepository}")).thenReturn(localRepository);
        when(enforcerRuleHelper.evaluate("${project.remoteArtifactRepositories}")).thenReturn(remoteRepositories);
        when(enforcerRuleHelper.getComponent(ArtifactResolver.class)).thenReturn(artifactResolver);
        when(enforcerRuleHelper.getComponent(ArtifactMetadataSource.class)).thenReturn(artifactMetadataSource);
        when(artifactResolver.resolve(any(ArtifactResolutionRequest.class))).thenReturn(new ArtifactResolutionResult());


        final ArtifactFinder artifactFinder = artifactFinderFactory.artifactFinderFrom(enforcerRuleHelper);
        assertThat(artifactFinder, instanceOf(MavenArtifactFinder.class));

        artifactFinder.artifactOf(dummyDependency());

        verifyDependencyResolvedUsing(artifactResolver, localRepository, remoteRepositories);


    }

    private void verifyDependencyResolvedUsing(final ArtifactResolver artifactResolver, final ArtifactRepository localRepository, final List<ArtifactRepository> remoteRepositories) {
        final ArgumentCaptor<ArtifactResolutionRequest> artifactResolutionRequestCaptor = ArgumentCaptor.forClass(ArtifactResolutionRequest.class);
        verify(artifactResolver).resolve(artifactResolutionRequestCaptor.capture());
        final ArtifactResolutionRequest artifactResolutionRequest = artifactResolutionRequestCaptor.getValue();

        assertThat(artifactResolutionRequest.getLocalRepository(), is(localRepository));
        assertThat(artifactResolutionRequest.getRemoteRepositories(), is(remoteRepositories));
    }

    private Dependency dummyDependency() {
        final Dependency dependency = new Dependency();
        dependency.setArtifactId(NOT_USED);
        dependency.setGroupId(NOT_USED);
        dependency.setVersion(NOT_USED);
        return dependency;
    }
}
