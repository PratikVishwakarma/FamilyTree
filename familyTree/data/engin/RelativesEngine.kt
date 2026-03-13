package com.pratik.learning.familyTree.data.engin

import com.pratik.learning.familyTree.data.local.dao.FamilyTreeDao
import com.pratik.learning.familyTree.data.local.dto.FamilyMember
import com.pratik.learning.familyTree.data.local.dto.FamilyRelation
import com.pratik.learning.familyTree.data.local.dto.MemberRelationAR
import com.pratik.learning.familyTree.data.local.dto.MemberWithSpouseDto
import com.pratik.learning.familyTree.utils.DateUtils.calculateAgeFromDob
import com.pratik.learning.familyTree.utils.FATHER_SIDE_COUSIN_TYPE
import com.pratik.learning.familyTree.utils.GENDER_TYPE_FEMALE
import com.pratik.learning.familyTree.utils.GENDER_TYPE_MALE
import com.pratik.learning.familyTree.utils.MOTHER_SIDE_COUSIN_TYPE
import com.pratik.learning.familyTree.utils.RELATION_TYPE_BROTHER
import com.pratik.learning.familyTree.utils.RELATION_TYPE_BROTHER_OF_MOTHER
import com.pratik.learning.familyTree.utils.RELATION_TYPE_BROTHER_OF_WIFI
import com.pratik.learning.familyTree.utils.RELATION_TYPE_COUSIN_BROTHER_FATHER_SIDE
import com.pratik.learning.familyTree.utils.RELATION_TYPE_COUSIN_BROTHER_MOTHER_SIDE
import com.pratik.learning.familyTree.utils.RELATION_TYPE_COUSIN_SISTER_FATHER_SIDE
import com.pratik.learning.familyTree.utils.RELATION_TYPE_COUSIN_SISTER_MOTHER_SIDE
import com.pratik.learning.familyTree.utils.RELATION_TYPE_DAUGHTER
import com.pratik.learning.familyTree.utils.RELATION_TYPE_DAUGHTER_OF_BROTHER
import com.pratik.learning.familyTree.utils.RELATION_TYPE_DAUGHTER_OF_SISTER
import com.pratik.learning.familyTree.utils.RELATION_TYPE_ELDER_BROTHER_OF_FATHER
import com.pratik.learning.familyTree.utils.RELATION_TYPE_ELDER_BROTHER_OF_HUSBAND
import com.pratik.learning.familyTree.utils.RELATION_TYPE_FATHER
import com.pratik.learning.familyTree.utils.RELATION_TYPE_FATHER_IN_LAW
import com.pratik.learning.familyTree.utils.RELATION_TYPE_GRANDCHILD
import com.pratik.learning.familyTree.utils.RELATION_TYPE_GRANDCHILD_FEMALE
import com.pratik.learning.familyTree.utils.RELATION_TYPE_GRANDCHILD_MOTHER_SIDE
import com.pratik.learning.familyTree.utils.RELATION_TYPE_GRANDCHILD_MOTHER_SIDE_FEMALE
import com.pratik.learning.familyTree.utils.RELATION_TYPE_GRANDFATHER_F
import com.pratik.learning.familyTree.utils.RELATION_TYPE_GRANDFATHER_M
import com.pratik.learning.familyTree.utils.RELATION_TYPE_GRANDMOTHER_F
import com.pratik.learning.familyTree.utils.RELATION_TYPE_GRANDMOTHER_M
import com.pratik.learning.familyTree.utils.RELATION_TYPE_HUSBAND
import com.pratik.learning.familyTree.utils.RELATION_TYPE_MOTHER
import com.pratik.learning.familyTree.utils.RELATION_TYPE_MOTHER_IN_LAW
import com.pratik.learning.familyTree.utils.RELATION_TYPE_SISTER
import com.pratik.learning.familyTree.utils.RELATION_TYPE_SISTER_OF_FATHER
import com.pratik.learning.familyTree.utils.RELATION_TYPE_SISTER_OF_HUSBAND
import com.pratik.learning.familyTree.utils.RELATION_TYPE_SISTER_OF_MOTHER
import com.pratik.learning.familyTree.utils.RELATION_TYPE_SISTER_OF_WIFI
import com.pratik.learning.familyTree.utils.RELATION_TYPE_SON
import com.pratik.learning.familyTree.utils.RELATION_TYPE_SON_OF_BROTHER
import com.pratik.learning.familyTree.utils.RELATION_TYPE_SON_OF_SISTER
import com.pratik.learning.familyTree.utils.RELATION_TYPE_WIFE
import com.pratik.learning.familyTree.utils.RELATION_TYPE_YOUNGER_BROTHER_OF_FATHER
import com.pratik.learning.familyTree.utils.RELATION_TYPE_YOUNGER_BROTHER_OF_HUSBAND
import com.pratik.learning.familyTree.utils.isElderOne
import com.pratik.learning.familyTree.utils.logger
import kotlinx.coroutines.flow.first
import kotlin.collections.forEach


object RelativesEngine {
    lateinit var dao: FamilyTreeDao

    suspend fun fetchAllRelativesForMember(
        memberId: Int,
        familyDao: FamilyTreeDao
    ): MemberRelationAR {
        logger("RelativesEngin", "fetchAllRelativesForMember")
        this.dao = familyDao
        val relatives = MemberRelationAR()
        val relations = dao.getRelationsForMember(memberId).first()
        relatives.member = dao.getMemberById(memberId)
        getRelations(memberId = memberId, relations = relations, relatives = relatives)
        logger("RelativesEngin", "fetchAllRelativesForMember:: from member = $memberId : $relatives")
        return relatives
    }


    /**
     * helper function to label the actual relations of the member
     * */
    suspend fun getRelations(
        memberId: Int,
        relations: List<FamilyRelation>,
        relatives: MemberRelationAR
    ) {
        logger("RelativesEngin", "getRelations called for memberId: $memberId")
        relations.forEach { relation ->
            logger(
                "RelativesEngin",
                "getRelations called for memberId: $memberId relations: $relation"
            )

            val memberDetails = dao.getMemberById(relation.relatesToMemberId)
            memberDetails?.let {
                when (relation.relationType) {
                    RELATION_TYPE_FATHER -> {
                        relatives.parents.add(Pair(RELATION_TYPE_FATHER, it))
                        fetchGrandParents(it, isParental = true, relatives = relatives)
                    }

                    RELATION_TYPE_MOTHER -> {
                        relatives.parents.add(Pair(RELATION_TYPE_MOTHER, it))
                        fetchGrandParents(it, isParental = false, relatives = relatives)
                    }

                    RELATION_TYPE_WIFE, RELATION_TYPE_HUSBAND -> {
                        val spouse = dao.getSpouse(memberId)
                        spouse?.let { sp ->
                            relatives.spouse = Pair(
                                if (it.gender == GENDER_TYPE_MALE) RELATION_TYPE_HUSBAND else RELATION_TYPE_WIFE,
                                sp
                            )
                        }
                    }
                }
            }
        }
        relatives.spouse?.let {
            fetchInLawsDetails(it.second.spouseDetails, relatives)
            fetchMemberChildrenWithSpouse(memberId, relatives)
        }
        fetchSiblings(memberId, relatives)
    }

    suspend fun getMemberChildren(memberId: Int): List<FamilyMember> {
        logger("RelativesEngin", "getChildren:: memberId = $memberId")
        return dao.getChildren(memberId) ?: emptyList()
    }

    suspend fun getMemberChildrenWithSpouse(
        memberId: Int
    ): List<MemberWithSpouseDto> {
        logger("RelativesEngin", "getChildrenWithSpouse:: memberId = $memberId")
        return dao.getChildrenWithSpouse(memberId)
    }

    /**
     * to fetch the children with spouse if exist of the given memberId
     * @param memberId: Member id so that that child can be excluded from the result
     * @param relatives: Relatives of the Member to fetch parents details and to update the sibling data
     * @param childrenOf: whome children are requested 0 for direct/self Children 1 for father side uncle aunt (Parental Cousins), 2 for mother side uncle aunt (Maternal Cousins)
     * */
    suspend fun fetchMemberChildrenWithSpouse(
        memberId: Int,
        relatives: MemberRelationAR,
        childrenOf: Int = 0
    ) {
        logger("RelativesEngin", "fetchChildren: for member: $memberId  childrenOf: $childrenOf")
        val children = getMemberChildrenWithSpouse(memberId)
        logger("RelativesEngin", "total children: $children")
        children.forEach { child ->
            if (child.innerMember.memberId != memberId) {
                logger("RelativesEngin", "child: $child")
                when (child.innerMember.gender) {
                    GENDER_TYPE_MALE -> {
                        when (childrenOf) {
                            0 -> {
                                relatives.children.add(Pair(RELATION_TYPE_SON, child))
                                // fetch grand children
                                fetchGrandChildren(child.innerMember.memberId, relatives, false)
                            }

                            FATHER_SIDE_COUSIN_TYPE -> relatives.uncleAuntFatherSideChildren.add(
                                Pair(
                                    RELATION_TYPE_COUSIN_BROTHER_FATHER_SIDE,
                                    child
                                )
                            )

                            MOTHER_SIDE_COUSIN_TYPE -> relatives.uncleAuntMotherSideChildren.add(
                                Pair(
                                    RELATION_TYPE_COUSIN_BROTHER_MOTHER_SIDE,
                                    child
                                )
                            )
                        }
                    }

                    GENDER_TYPE_FEMALE -> {
                        when (childrenOf) {
                            0 -> {
                                relatives.children.add(Pair(RELATION_TYPE_DAUGHTER, child))
                                // fetch grand children
                                fetchGrandChildren(child.innerMember.memberId, relatives, true)
                            }

                            FATHER_SIDE_COUSIN_TYPE -> relatives.uncleAuntFatherSideChildren.add(
                                Pair(
                                    RELATION_TYPE_COUSIN_SISTER_FATHER_SIDE,
                                    child
                                )
                            )

                            MOTHER_SIDE_COUSIN_TYPE -> relatives.uncleAuntMotherSideChildren.add(
                                Pair(
                                    RELATION_TYPE_COUSIN_SISTER_MOTHER_SIDE,
                                    child
                                )
                            )
                        }
                    }
                }
            }
        }
    }


    suspend fun fetchGrandParents(
        member: FamilyMember,
        isParental: Boolean = true,
        relatives: MemberRelationAR
    ) {
        logger("RelativesEngin", "fetchGrandParents for isParental: $isParental  member: $member")
        val parentsWithMemberId = getParentsByMemberId(member.memberId, dao)
        logger("RelativesEngin", "fetchGrandParents: $parentsWithMemberId")
        parentsWithMemberId.forEach { parent ->
            when (parent.first) {
                RELATION_TYPE_FATHER -> {
                    if (isParental) {
                        relatives.grandParentsFather.add(
                            Pair(
                                RELATION_TYPE_GRANDFATHER_F,
                                parent.second
                            )
                        )
                        relatives.parents.firstOrNull { it.second.gender == GENDER_TYPE_MALE }
                            ?.let { father ->
                                fetchUncleAndAunt(
                                    parentId = father.second.memberId,
                                    relatives,
                                    true
                                )
                            }
                    } else {
                        relatives.grandParentsMother.add(
                            Pair(
                                RELATION_TYPE_GRANDFATHER_M,
                                parent.second
                            )
                        )
                        relatives.parents.firstOrNull { it.second.gender == GENDER_TYPE_FEMALE }
                            ?.let { mother ->
                                fetchUncleAndAunt(
                                    parentId = mother.second.memberId,
                                    relatives,
                                    false
                                )
                            }
                    }
                }

                RELATION_TYPE_MOTHER -> {
                    if (isParental)
                        relatives.grandParentsFather.add(
                            Pair(
                                RELATION_TYPE_GRANDMOTHER_F,
                                parent.second
                            )
                        )
                    else
                        relatives.grandParentsMother.add(
                            Pair(
                                RELATION_TYPE_GRANDMOTHER_M,
                                parent.second
                            )
                        )
                }
            }
        }
    }


    /**
     * this will fetch the member's In-Laws details
     * */
    suspend fun fetchInLawsDetails(
        spouse: FamilyMember,
        relatives: MemberRelationAR,
        
    ) {
        logger("RelativesEngin", "fetchInLawsDetails for spouse: $spouse")
        val parentsWithMemberId = getParentsByMemberId(spouse.memberId, dao)
        logger("RelativesEngin", "parentsWithMemberId: $parentsWithMemberId")
        parentsWithMemberId.forEach { parent ->
            when (parent.first) {
                RELATION_TYPE_FATHER -> {
                    relatives.inLaws.add(Pair(RELATION_TYPE_FATHER_IN_LAW, parent.second))
                    relatives.spouse?.second?.spouseDetails?.memberId?.let { spouseId ->
                        fetchSpouseSiblings(spouseId, relatives)
                    }
                }

                RELATION_TYPE_MOTHER -> {
                    relatives.inLaws.add(Pair(RELATION_TYPE_MOTHER_IN_LAW, parent.second))
                }
            }
        }
    }

    suspend fun getParentsByMemberId(
        memberId: Int,
        dao: FamilyTreeDao
    ): List<Pair<String, FamilyMember>> {
        logger("RelativesEngin", "getParentsWithMemberId:: memberId = $memberId")
        val parents = mutableListOf<Pair<String, FamilyMember>>()
        val father = dao.getImmediateParentByType(memberId, RELATION_TYPE_FATHER)
        father?.let {
            parents.add(Pair(RELATION_TYPE_FATHER, father))
        }
        val mother = dao.getImmediateParentByType(memberId, RELATION_TYPE_MOTHER)
        mother?.let {
            parents.add(Pair(RELATION_TYPE_MOTHER, mother))
        }
        return parents
    }


    /**
     * to fetch the grand children with spouse if exist of the given memberId
     * @param memberId: Member id so that that child can be excluded from the result (this will be the sibling id of actual member)
     * @param relatives: Relatives of the Member to fetch parents details and to update the sibling data
     * @param isDaughter: the children of daughter sister or not to identify (naati or poota) relation
     * */
    private suspend fun fetchGrandChildren(
        memberId: Int,
        relatives: MemberRelationAR,
        isDaughter: Boolean = false
    ) {
        logger(
            "RelativesEngin",
            "fetchGrandChildren: for member: $memberId  isDaughter: $isDaughter"
        )
        val children = getMemberChildrenWithSpouse(memberId)
        logger("RelativesEngin", "total children: $children")
        children.forEach { child ->
            if (child.innerMember.memberId != memberId) {
                logger("RelativesEngin", "child: $child")
                when (child.innerMember.gender) {
                    GENDER_TYPE_MALE -> {
                        if (isDaughter)
                            relatives.grandchildren.add(
                                Pair(
                                    RELATION_TYPE_GRANDCHILD_MOTHER_SIDE,
                                    child
                                )
                            )
                        else
                            relatives.grandchildren.add(Pair(RELATION_TYPE_GRANDCHILD, child))
                    }

                    GENDER_TYPE_FEMALE -> {
                        if (isDaughter)
                            relatives.grandchildren.add(
                                Pair(
                                    RELATION_TYPE_GRANDCHILD_MOTHER_SIDE_FEMALE,
                                    child
                                )
                            )
                        else
                            relatives.grandchildren.add(
                                Pair(
                                    RELATION_TYPE_GRANDCHILD_FEMALE,
                                    child
                                )
                            )
                    }
                }
            }
        }
    }


    /**
     * to fetch the children with spouse if exist of the given memberId
     * @param memberId: Member id so that that child can be excluded from the result (this will be the sibling id of actual member)
     * @param relatives: Relatives of the Member to fetch parents details and to update the sibling data
     * @param isSisters: the sibling is sister or not to identify (bhanja or bhatija) relation
     * */
    private suspend fun fetchSiblingsChildren(
        memberId: Int,
        relatives: MemberRelationAR,
        isSisters: Boolean = false
    ) {
        logger(
            "RelativesEngin",
            "fetchSiblingsChildren: for member: $memberId  isSisters: $isSisters"
        )
        val children = getMemberChildrenWithSpouse(memberId)
        logger("RelativesEngin", "total children: $children")
        children.forEach { child ->
            if (child.innerMember.memberId != memberId) {
                logger("RelativesEngin", "child: $child")
                when (child.innerMember.gender) {
                    GENDER_TYPE_MALE -> {
                        if (isSisters)
                            relatives.siblingsChildren.add(Pair(RELATION_TYPE_SON_OF_SISTER, child))
                        else
                            relatives.siblingsChildren.add(
                                Pair(
                                    RELATION_TYPE_SON_OF_BROTHER,
                                    child
                                )
                            )
                    }

                    GENDER_TYPE_FEMALE -> {
                        if (isSisters)
                            relatives.siblingsChildren.add(
                                Pair(
                                    RELATION_TYPE_DAUGHTER_OF_SISTER,
                                    child
                                )
                            )
                        else
                            relatives.siblingsChildren.add(
                                Pair(
                                    RELATION_TYPE_DAUGHTER_OF_BROTHER,
                                    child
                                )
                            )
                    }
                }
            }
        }
    }


    /**
     * to fetch the siblings with spouse of the member
     * technically it will fetch the children and their spouse of the actual member's parents
     * since we only have spouse and parent <-> child relations ship
     * @param memberId: Member id so that that child can be excluded from the result
     * @param relatives: Relatives of the Member to fetch parents details and to update the sibling data
     * */
    private suspend fun fetchSiblings(
        memberId: Int,
        relatives: MemberRelationAR,
        
    ) {
        relatives.parents.forEach { parent ->
            logger("RelativesEngin", "FetchSiblings: for member: $parent")
            val siblings = getMemberChildrenWithSpouse(parent.second.memberId)
//            logger("siblings: $siblings")
            siblings.forEach { sibling ->
                if (sibling.innerMember.memberId != memberId) {
//                    logger("sibling: $sibling")
                    when (sibling.innerMember.gender) {
                        GENDER_TYPE_MALE -> {
                            relatives.siblings.add(Pair(RELATION_TYPE_BROTHER, sibling))
                            fetchSiblingsChildren(sibling.innerMember.memberId, relatives)
                        }

                        GENDER_TYPE_FEMALE -> {
                            relatives.siblings.add(Pair(RELATION_TYPE_SISTER, sibling))
                            fetchSiblingsChildren(
                                sibling.innerMember.memberId,
                                relatives,
                                isSisters = true
                            )
                        }
                    }
                }
            }
        }
    }


    /**
     * to fetch the siblings with spouse of the member's spouse
     * technically it will fetch the children and their spouse of the actual member's parents
     * since we only have spouse and parent <-> child relations ship
     * @param spouseId: Member's spouse id so that child can be excluded from the result
     * @param relatives: Relatives of the Member to fetch parents details and to update the sibling data
     * */
    private suspend fun fetchSpouseSiblings(spouseId: Int, relatives: MemberRelationAR) {
        relatives.inLaws.forEach { parent ->
            logger("RelativesEngin", "fetchSpouseSiblings: for member: $parent")
            val siblings = getMemberChildrenWithSpouse(parent.second.memberId)
            siblings.forEach { sibling ->
                if (sibling.innerMember.memberId != spouseId) {
                    when (sibling.innerMember.gender) {
                        GENDER_TYPE_MALE -> {
                            if (relatives.member?.gender == GENDER_TYPE_MALE) {
                                relatives.spouseSiblings.add(
                                    Pair(
                                        RELATION_TYPE_BROTHER_OF_WIFI,
                                        sibling
                                    )
                                ) // sala
                            } else {
                                val isElder =
                                    (relatives.spouse?.second?.spouseDetails?.dob ?: "").isElderOne(
                                        sibling.innerMember.dob
                                    )
                                relatives.spouseSiblings.add(
                                    Pair(
                                        if (isElder) RELATION_TYPE_YOUNGER_BROTHER_OF_HUSBAND else RELATION_TYPE_ELDER_BROTHER_OF_HUSBAND,
                                        sibling
                                    )
                                ) // devar/jeth
                            }
                        }

                        GENDER_TYPE_FEMALE -> {
                            if (relatives.member?.gender == GENDER_TYPE_MALE) {
                                relatives.spouseSiblings.add(
                                    Pair(
                                        RELATION_TYPE_SISTER_OF_WIFI,
                                        sibling
                                    )
                                ) // sali
                            } else {
                                relatives.spouseSiblings.add(
                                    Pair(
                                        RELATION_TYPE_SISTER_OF_HUSBAND,
                                        sibling
                                    )
                                ) // nanad
                            }
                        }
                    }
                }
            }
        }
    }


    /**
     * to fetch the uncle and aunt of the member for both father and mother side
     * technically it will fetch the children and their spouse of the actual member's grandParents
     * since we only have spouse and parent <-> child relations ship
     * @param parentId: Member's parent id so that that child can be excluded from the result
     * @param isParentUncleAunt: true for father side, false for mother side
     * @param relatives: Relatives of the Member to fetch grandParents details and to update the sibling data
     * */
    private suspend fun fetchUncleAndAunt(
        parentId: Int,
        relatives: MemberRelationAR,
        isParentUncleAunt: Boolean = true
    ) {
        logger("fetchUncleAndAunt: for parentId: $parentId isParentUncleAunt: $isParentUncleAunt")

        val grandParents =
            if (isParentUncleAunt) relatives.grandParentsFather else relatives.grandParentsMother

        grandParents.forEach { parent ->
//            logger("fetchUncleAndAunt: for member: $parent")
            val siblings = getMemberChildrenWithSpouse(parent.second.memberId)
//            logger("fetchUncleAndAunt: $siblings")
            siblings.forEach { sibling ->
                if (sibling.innerMember.memberId != parentId) {
//                    logger("fetchUncleAndAunt: $sibling")
                    if (isParentUncleAunt) {
                        val isElder =
                            calculateAgeFromDob(parent.second.dob) > calculateAgeFromDob(sibling.innerMember.dob)

                        when (sibling.innerMember.gender) {
                            GENDER_TYPE_MALE ->
                                relatives.uncleAuntFatherSide.add(
                                    Pair(
                                        if (isElder) RELATION_TYPE_ELDER_BROTHER_OF_FATHER else RELATION_TYPE_YOUNGER_BROTHER_OF_FATHER,
                                        sibling
                                    )
                                )

                            GENDER_TYPE_FEMALE ->
                                relatives.uncleAuntFatherSide.add(
                                    Pair(
                                        RELATION_TYPE_SISTER_OF_FATHER,
                                        sibling
                                    )
                                )
                        }
                        // fetch uncle/aunt's children father side
                        fetchMemberChildrenWithSpouse(
                            sibling.innerMember.memberId,
                            relatives,
                            childrenOf = FATHER_SIDE_COUSIN_TYPE
                        )
                    } else {
                        when (sibling.innerMember.gender) {
                            GENDER_TYPE_MALE ->
                                relatives.uncleAuntMotherSide.add(
                                    Pair(
                                        RELATION_TYPE_BROTHER_OF_MOTHER,
                                        sibling
                                    )
                                )

                            GENDER_TYPE_FEMALE ->
                                relatives.uncleAuntMotherSide.add(
                                    Pair(
                                        RELATION_TYPE_SISTER_OF_MOTHER,
                                        sibling
                                    )
                                )
                        }
                        // fetch uncle/aunt's children Mother side
                        fetchMemberChildrenWithSpouse(
                            sibling.innerMember.memberId,
                            relatives,
                            childrenOf = MOTHER_SIDE_COUSIN_TYPE
                        )
                    }
                }
            }
        }
    }

}