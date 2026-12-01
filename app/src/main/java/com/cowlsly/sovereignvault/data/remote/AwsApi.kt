package com.cowlsly.sovereignvault.data.remote

import com.cowlsly.sovereignvault.data.model.AwsIdentity
import com.cowlsly.sovereignvault.data.model.AwsResource
import retrofit2.Response
import retrofit2.http.*

/**
 * AWS API interfaces for Sovereign Vault.
 * Uses STS for identity verification and read-only resource listing.
 */
interface AwsApi {

    // STS - Security Token Service
    @POST("/")
    suspend fun getCallerIdentity(
        @Header("X-Amz-Target") target: String = "AWSSecurityTokenService.GetCallerIdentity",
        @Header("Content-Type") contentType: String = "application/x-www-form-urlencoded",
        @Body body: String = "Action=GetCallerIdentity&Version=2011-06-15"
    ): Response<AwsCallerIdentityResponse>

    @POST("/")
    suspend fun assumeRole(
        @Header("X-Amz-Target") target: String = "AWSSecurityTokenService.AssumeRole",
        @Header("Content-Type") contentType: String = "application/x-www-form-urlencoded",
        @Body body: String
    ): Response<AwsAssumeRoleResponse>

    // IAM (read-only)
    @POST("/")
    suspend fun listUsers(
        @Header("X-Amz-Target") target: String = "IAM.ListUsers",
        @Header("Content-Type") contentType: String = "application/x-www-form-urlencoded",
        @Body body: String
    ): Response<AwsListUsersResponse>

    @POST("/")
    suspend fun listRoles(
        @Header("X-Amz-Target") target: String = "IAM.ListRoles",
        @Header("Content-Type") contentType: String = "application/x-www-form-urlencoded",
        @Body body: String
    ): Response<AwsListRolesResponse>

    @POST("/")
    suspend fun listPolicies(
        @Header("X-Amz-Target") target: String = "IAM.ListPolicies",
        @Header("Content-Type") contentType: String = "application/x-www-form-urlencoded",
        @Body body: String
    ): Response<AwsListPoliciesResponse>

    // EC2 (read-only)
    @POST("/")
    suspend fun describeInstances(
        @Header("X-Amz-Target") target: String = "AmazonEC2.DescribeInstances",
        @Header("Content-Type") contentType: String = "application/x-www-form-urlencoded",
        @Body body: String
    ): Response<AwsDescribeInstancesResponse>

    @POST("/")
    suspend fun describeRegions(
        @Header("X-Amz-Target") target: String = "AmazonEC2.DescribeRegions",
        @Header("Content-Type") contentType: String = "application/x-www-form-urlencoded",
        @Body body: String
    ): Response<AwsDescribeRegionsResponse>

    // S3 (read-only)
    @GET("/")
    suspend fun listBuckets(
        @Query("Action") action: String = "ListBuckets",
        @Query("Version") version: String = "2006-03-01"
    ): Response<AwsListBucketsResponse>

    // Lambda (read-only)
    @POST("/")
    suspend fun listFunctions(
        @Header("X-Amz-Target") target: String = "Lambda.ListFunctions",
        @Header("Content-Type") contentType: String = "application/x-www-form-urlencoded",
        @Body body: String
    ): Response<AwsListFunctionsResponse>

    // Secrets Manager (read-only)
    @POST("/")
    suspend fun listSecrets(
        @Header("X-Amz-Target") target: String = "SecretsManager.ListSecrets",
        @Header("Content-Type") contentType: String = "application/x-www-form-urlencoded",
        @Body body: String
    ): Response<AwsListSecretsResponse>

    @POST("/")
    suspend fun getSecretValue(
        @Header("X-Amz-Target") target: String = "SecretsManager.GetSecretValue",
        @Header("Content-Type") contentType: String = "application/x-www-form-urlencoded",
        @Body body: String
    ): Response<AwsGetSecretValueResponse>

    // CloudWatch (read-only)
    @POST("/")
    suspend fun getMetricStatistics(
        @Header("X-Amz-Target") target: String = "CloudWatch.GetMetricStatistics",
        @Header("Content-Type") contentType: String = "application/x-www-form-urlencoded",
        @Body body: String
    ): Response<AwsGetMetricStatisticsResponse>
}

// AWS Response DTOs
data class AwsCallerIdentityResponse(
    val GetCallerIdentityResult: AwsCallerIdentityResult? = null,
    val ResponseMetadata: AwsResponseMetadata? = null
)

data class AwsCallerIdentityResult(
    val UserId: String,
    val Account: String,
    val Arn: String
)

data class AwsAssumeRoleResponse(
    val AssumeRoleResult: AwsAssumeRoleResult? = null,
    val ResponseMetadata: AwsResponseMetadata? = null
)

data class AwsAssumeRoleResult(
    val Credentials: AwsCredentials? = null,
    val AssumedRoleUser: AwsAssumedRoleUser? = null,
    val PackedPolicySize: Int? = null
)

data class AwsCredentials(
    val AccessKeyId: String,
    val SecretAccessKey: String,
    val SessionToken: String,
    val Expiration: String
)

data class AwsAssumedRoleUser(
    val AssumedRoleId: String,
    val Arn: String
)

data class AwsListUsersResponse(
    val Users: List<AwsUser> = emptyList(),
    val IsTruncated: Boolean = false,
    val Marker: String? = null
)

data class AwsUser(
    val Path: String,
    val UserName: String,
    val UserId: String,
    val Arn: String,
    val CreateDate: String,
    val PasswordLastUsed: String? = null,
    val Tags: List<AwsTag> = emptyList()
)

data class AwsListRolesResponse(
    val Roles: List<AwsRole> = emptyList(),
    val IsTruncated: Boolean = false,
    val Marker: String? = null
)

data class AwsRole(
    val Path: String,
    val RoleName: String,
    val RoleId: String,
    val Arn: String,
    val CreateDate: String,
    val AssumeRolePolicyDocument: String,
    val Description: String? = null,
    val MaxSessionDuration: Int? = null,
    val Tags: List<AwsTag> = emptyList()
)

data class AwsListPoliciesResponse(
    val Policies: List<AwsPolicy> = emptyList(),
    val IsTruncated: Boolean = false,
    val Marker: String? = null
)

data class AwsPolicy(
    val PolicyName: String,
    val PolicyId: String,
    val Arn: String,
    val Path: String,
    val DefaultVersionId: String,
    val AttachmentCount: Int,
    val PermissionsBoundaryUsageCount: Int,
    val IsAttachable: Boolean,
    val CreateDate: String,
    val UpdateDate: String
)

data class AwsDescribeInstancesResponse(
    val Reservations: List<AwsReservation> = emptyList(),
    val NextToken: String? = null
)

data class AwsReservation(
    val Instances: List<AwsInstance> = emptyList(),
    val OwnerId: String,
    val ReservationId: String
)

data class AwsInstance(
    val InstanceId: String,
    val ImageId: String,
    val State: AwsInstanceState,
    val InstanceType: String,
    val KeyName: String? = null,
    val LaunchTime: String,
    val Placement: AwsPlacement? = null,
    val PrivateIpAddress: String? = null,
    val PublicIpAddress: String? = null,
    val VpcId: String? = null,
    val SubnetId: String? = null,
    val Tags: List<AwsTag> = emptyList()
)

data class AwsInstanceState(
    val Code: Int,
    val Name: String
)

data class AwsPlacement(
    val AvailabilityZone: String,
    val GroupName: String? = null,
    val Tenancy: String
)

data class AwsDescribeRegionsResponse(
    val Regions: List<AwsRegion> = emptyList()
)

data class AwsRegion(
    val RegionName: String,
    val Endpoint: String,
    val OptInStatus: String? = null
)

data class AwsListBucketsResponse(
    val Buckets: List<AwsBucket> = emptyList(),
    val Owner: AwsOwner? = null
)

data class AwsBucket(
    val Name: String,
    val CreationDate: String
)

data class AwsOwner(
    val DisplayName: String,
    val Id: String
)

data class AwsListFunctionsResponse(
    val Functions: List<AwsFunction> = emptyList(),
    val NextMarker: String? = null
)

data class AwsFunction(
    val FunctionName: String,
    val FunctionArn: String,
    val Runtime: String,
    val Role: String,
    val Handler: String,
    val CodeSize: Long,
    val Description: String? = null,
    val Timeout: Int,
    val MemorySize: Int,
    val LastModified: String,
    val CodeSha256: String,
    val Version: String,
    val VpcConfig: AwsVpcConfig? = null,
    val Environment: AwsEnvironment? = null,
    val Tags: Map<String, String> = emptyMap()
)

data class AwsVpcConfig(
    val SubnetIds: List<String> = emptyList(),
    val SecurityGroupIds: List<String> = emptyList(),
    val VpcId: String? = null
)

data class AwsEnvironment(
    val Variables: Map<String, String> = emptyMap()
)

data class AwsListSecretsResponse(
    val SecretList: List<AwsSecret> = emptyList(),
    val NextToken: String? = null
)

data class AwsSecret(
    val ARN: String,
    val Name: String,
    val Description: String? = null,
    val LastChangedDate: String? = null,
    val LastAccessedDate: String? = null,
    val Tags: List<AwsTag> = emptyList(),
    val RotationEnabled: Boolean? = null,
    val RotationRules: AwsRotationRules? = null,
    val LastRotatedDate: String? = null
)

data class AwsRotationRules(
    val AutomaticallyAfterDays: Int? = null
)

data class AwsGetSecretValueResponse(
    val ARN: String,
    val Name: String,
    val VersionId: String? = null,
    val SecretString: String? = null,
    val SecretBinary: String? = null,
    val VersionStages: List<String> = emptyList(),
    val CreatedDate: String
)

data class AwsGetMetricStatisticsResponse(
    val Datapoints: List<AwsDatapoint> = emptyList(),
    val Label: String
)

data class AwsDatapoint(
    val Timestamp: String,
    val Average: Double? = null,
    val Maximum: Double? = null,
    val Minimum: Double? = null,
    val Sum: Double? = null,
    val SampleCount: Double? = null,
    val Unit: String
)

data class AwsResponseMetadata(
    val RequestId: String
)

data class AwsTag(
    val Key: String,
    val Value: String
)