package uk.gov.justice.maven.rules.service;

import static java.lang.String.format;
import static java.util.Comparator.naturalOrder;
import static org.apache.maven.artifact.ArtifactUtils.isSnapshot;

import java.util.List;
import java.util.Optional;

import org.apache.maven.artifact.Artifact;
import org.apache.maven.artifact.DefaultArtifact;
import org.apache.maven.artifact.handler.DefaultArtifactHandler;
import org.apache.maven.artifact.metadata.ArtifactMetadataRetrievalException;
import org.apache.maven.artifact.metadata.ArtifactMetadataSource;
import org.apache.maven.artifact.repository.ArtifactRepository;
import org.apache.maven.artifact.resolver.ArtifactResolutionRequest;
import org.apache.maven.artifact.resolver.ArtifactResolver;
import org.apache.maven.artifact.versioning.ArtifactVersion;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.apache.maven.model.Dependency;

public class MavenArtifactFinder implements ArtifactFinder {

    private final ArtifactResolver artifactResolver;
    private final ArtifactMetadataSource artifactMetadataSource;
    private final ArtifactRepository localRepository;
    private final List<ArtifactRepository> remoteRepositories;

    public MavenArtifactFinder(final ArtifactResolver artifactResolver,
                               final ArtifactMetadataSource artifactMetadataSource,
                               final ArtifactRepository localRepository,
                               final List<ArtifactRepository> remoteRepositories) {
        this.artifactResolver = artifactResolver;
        this.artifactMetadataSource = artifactMetadataSource;
        this.localRepository = localRepository;
        this.remoteRepositories = remoteRepositories;
    }

    /**
     * Finds the highest released version of the dependency that has the same major version as the version in use.
     *
     * The major version is the Java version (17.104.x, 25.104.x), and the two lines are released side by side. A
     * Java 17 build must be compared with the latest Java 17 release, not with whichever release was deployed last,
     * which may be a Java 25 one with a different contract.
     */
    @Override
    public Optional<Artifact> latestArtifactOf(final Dependency dependency) {
        final DefaultArtifactVersion defaultArtifactVersion = new DefaultArtifactVersion(dependency.getVersion());
        final int majorVersion = defaultArtifactVersion.getMajorVersion();
        final List<ArtifactVersion> artifactVersions = releasedVersionsOf(dependency);

        final Optional<ArtifactVersion> latestArtifactVersionWithSameMajorVersion = artifactVersions.stream()
                .filter(artifactVersion -> artifactVersion.getMajorVersion() == majorVersion)
                .filter(artifactVersion -> !isSnapshot(artifactVersion.toString()))
                .max(naturalOrder());

        return latestArtifactVersionWithSameMajorVersion.flatMap(artifactVersion -> artifactOf(withVersion(dependency, artifactVersion)));
    }

    @Override
    public Optional<Artifact> artifactOf(final Dependency dependency) {
        final ArtifactResolutionRequest artifactResolutionRequest = new ArtifactResolutionRequest();
        artifactResolutionRequest.setLocalRepository(localRepository);
        artifactResolutionRequest.setRemoteRepositories(remoteRepositories);
        artifactResolutionRequest.setArtifact(artifactFrom(dependency));

        return artifactResolver.resolve(artifactResolutionRequest).getArtifacts().stream().findFirst();
    }

    private List<ArtifactVersion> releasedVersionsOf(final Dependency dependency) {
        final Artifact artifact = artifactFrom(dependency);

        try {
            return artifactMetadataSource.retrieveAvailableVersions(artifact, localRepository, remoteRepositories);
        } catch (final ArtifactMetadataRetrievalException e) {
            throw new IllegalStateException(format("Failed to read the released versions of '%s:%s'",
                    dependency.getGroupId(),
                    dependency.getArtifactId()), e);
        }
    }

    private Artifact artifactFrom(final Dependency dependency) {
        return new DefaultArtifact(dependency.getGroupId(),
                dependency.getArtifactId(), dependency.getVersion(), dependency.getScope(), dependency.getType(),
                dependency.getClassifier(), new DefaultArtifactHandler(dependency.getType()));
    }

    private Dependency withVersion(final Dependency dependency, final ArtifactVersion artifactVersion) {
        final Dependency dependencyWithVersion = dependency.clone();
        dependencyWithVersion.setVersion(artifactVersion.toString());
        return dependencyWithVersion;
    }
}
